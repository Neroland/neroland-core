package za.co.neroland.nerolandcore.telemetry.pack;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.platform.Services;

/**
 * Reports problems that keep the Neroland 2 modpack from starting, whichever mod they come from.
 *
 * <ul>
 *   <li><b>Only in the pack:</b> without the pack's marker file ({@link PackInfo#FILE}) nothing here runs.</li>
 *   <li><b>Only starting:</b> nothing from after a world was joined is ever sent. What the Nero mods report
 *       themselves is left out, so nothing arrives twice.</li>
 *   <li><b>Afterwards:</b> the loader can refuse to start the game before Core exists, so the files it left are read at
 *       the next start; a crash while Core is there is reported as the game closes.</li>
 *   <li><b>Opt-out:</b> {@code enabled=false} in {@link PackReportState#SWITCH}, or Core's {@code telemetryEnabled=false},
 *       which is then written there as well because an update of the pack replaces Core's own config file.</li>
 * </ul>
 */
public final class PackReports {

    /** The pack's Sentry project: a public key that can only send, in the EU. */
    private static final String DSN =
            "https://8a9ce637fb7f9c73b5f51c355f76134a@o4511183823241216.ingest.de.sentry.io/4512701648535632";
    /** For trying it out: a receiver on this very computer instead. Any other address is ignored. */
    private static final String TEST_DSN = "nerolandcore.packReportsTo";

    /** The last start's log is still being packed away when this one begins. */
    private static final long WAIT = 15_000;
    private static final long MAX_AGE = 7L * 24 * 60 * 60 * 1000;
    private static final int MAX_FILES = 10;
    private static final int MAX_REPORTS = 5;
    private static final int MAX_BYTES = 4 * 1024 * 1024;
    private static final int MAX_MODS = 300;

    private static final Pattern PLAYER = Pattern.compile("--username[= ]+(\\S+)");
    private static final Pattern CACHED = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]{1,40})\"");
    /** Account names that say nothing about anybody, but do turn up in errors. */
    private static final Set<String> NOBODY = Set.of("minecraft", "server", "user", "admin", "root", "player", "java",
            "games", "container", "ubuntu", "localhost");

    private static volatile @Nullable PackReports running;

    private final PackInfo pack;
    private final Path configDir;
    private final PackReportState state;
    private final ReentrantLock sending = new ReentrantLock();
    private volatile boolean joined;

    private PackReports(PackInfo pack, Path configDir, PackReportState state) {
        this.pack = pack;
        this.configDir = configDir;
        this.state = state;
    }

    /**
     * Called once as Core starts.
     *
     * @param telemetryEnabled Core's own switch for reports
     */
    public static synchronized void init(boolean telemetryEnabled) {
        try {
            Path configDir = Services.PLATFORM.getConfigDir().toAbsolutePath();
            PackInfo pack = PackInfo.read(configDir);
            if (pack == null || running != null) {
                return;
            }
            PackReportState state = new PackReportState(configDir);
            if (!telemetryEnabled) {
                state.writeSwitch(false);
                return;
            }
            if (!state.enabled()) {
                return;
            }
            PackReports reports = new PackReports(pack, configDir, state);
            running = reports;
            reports.begin();
        } catch (RuntimeException | LinkageError e) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Problem reports of Neroland 2 are off: {}",
                    e.getClass().getSimpleName());
        }
    }

    /** Called when a player is in a world, as often as it suits the caller. From here on nothing new is reported. */
    public static void joinedWorld() {
        PackReports reports = running;
        if (reports != null && !reports.joined) {
            reports.joined = true;
            long now = System.currentTimeMillis();
            thread("nerolandcore-pack-joined", () -> {
                synchronized (reports.state) {
                    reports.state.join(now);
                    reports.state.save();
                }
            }).start();
        }
    }

    private void begin() {
        long now = System.currentTimeMillis();
        boolean first;
        synchronized (state) {
            state.load();
            first = state.scanned == 0;
            if (first) {
                state.scanned = now; // what happened before reports existed stays where it is
            }
            state.begin(now);
            state.save();
        }
        if (!first) {
            thread("nerolandcore-pack-reports", () -> {
                try {
                    Thread.sleep(WAIT);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                if (report(true)) {
                    synchronized (state) {
                        state.scanned = now;
                        state.save();
                    }
                }
            }).start();
        }
        Runtime.getRuntime().addShutdownHook(thread("nerolandcore-pack-shutdown", () -> report(false)));
        NerolandCoreCommon.LOGGER.info("[Neroland Core] Neroland 2 reports problems that keep the game from starting "
                + "(anonymous, EU servers; opt out via enabled=false in config/{}).", PackReportState.SWITCH);
    }

    private static Thread thread(String name, Runnable work) {
        Thread thread = new Thread(() -> {
            try {
                work.run();
            } catch (RuntimeException | LinkageError e) {
                NerolandCoreCommon.LOGGER.debug("[Neroland Core] A problem report failed: {}",
                        e.getClass().getSimpleName());
            }
        }, name);
        thread.setDaemon(true);
        return thread;
    }

    /**
     * Looks at the files written since the last look and sends what is new.
     *
     * @param logs whether to look at the logs of earlier starts as well
     * @return false when something has to be tried again at the next start
     */
    private boolean report(boolean logs) {
        // Never make the game wait for a report that is already on its way while it closes.
        if (!sending.tryLock()) {
            return false;
        }
        try {
            if (!state.enabled()) {
                return true; // switched off since the game started
            }
            List<PackReport> reports = read(logs);
            if (reports.isEmpty()) {
                return true;
            }
            List<String> mods = mods();
            Map<String, String> tags = tags(mods);
            for (PackReport report : reports) {
                PackEnvelope.Answer answer = PackEnvelope.send(dsn(), PackEnvelope.event(report, PackEnvelope.newId(),
                        "neroland-2-" + pack.edition() + "@" + pack.version(),
                        Services.PLATFORM.isDevelopmentEnvironment() ? "development" : "production", tags, mods));
                if (answer == PackEnvelope.Answer.TRY_LATER) {
                    return false;
                }
                synchronized (state) {
                    state.sent.add(key(report));
                    state.save();
                }
            }
            return true;
        } finally {
            sending.unlock();
        }
    }

    /** The same problem is worth hearing about again from the next version of the pack. */
    private String key(PackReport report) {
        return report.key() + "@" + pack.version();
    }

    private List<PackReport> read(boolean logs) {
        Path game = configDir.getParent();
        PackReportReader reader = new PackReportReader(new PackScrubber(names(game)));
        long from;
        Set<String> sent;
        synchronized (state) {
            from = Math.max(state.scanned, System.currentTimeMillis() - MAX_AGE);
            sent = Set.copyOf(state.sent);
        }
        List<PackReport> found = new ArrayList<>();
        for (Path file : newFiles(game.resolve("crash-reports"), "crash-", ".txt", from)) {
            long time = modified(file);
            found.add(reader.crash(text(file), time, joinedAt(time)));
        }
        for (Path file : newFiles(game, "hs_err_pid", ".log", from)) {
            long time = modified(file);
            found.add(joinedAt(time) ? null : reader.nativeCrash(text(file), time));
        }
        if (logs) {
            for (Path file : newFiles(game.resolve("logs"), "", ".log.gz", from)) {
                found.add(reader.log(text(file), modified(file)));
            }
        }
        List<PackReport> fresh = new ArrayList<>();
        List<String> keys = new ArrayList<>();
        for (PackReport report : found) {
            if (report != null && !sent.contains(key(report)) && !keys.contains(key(report))
                    && fresh.size() < MAX_REPORTS) {
                keys.add(key(report));
                fresh.add(report);
            }
        }
        return fresh;
    }

    private boolean joinedAt(long time) {
        synchronized (state) {
            return state.joinedAt(time);
        }
    }

    /** The newest files of a folder that were written after {@code from}. */
    private static List<Path> newFiles(Path folder, String start, String end, long from) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(f -> f.getFileName().toString().startsWith(start) && f.getFileName().toString().endsWith(end))
                    .filter(f -> Files.isRegularFile(f) && modified(f) >= from)
                    .sorted(Comparator.comparingLong(PackReports::modified).reversed())
                    .limit(MAX_FILES).toList();
        } catch (IOException | java.io.UncheckedIOException e) {
            return List.of();
        }
    }

    private static long modified(Path file) {
        try {
            return Files.getLastModifiedTime(file).toMillis();
        } catch (IOException e) {
            return 0;
        }
    }

    private static String text(Path file) {
        try (InputStream raw = Files.newInputStream(file);
                InputStream in = file.toString().endsWith(".gz") ? new GZIPInputStream(raw) : raw) {
            return new String(in.readNBytes(MAX_BYTES), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }

    /** Names that are taken out of every report. They are used for that only and never leave the computer. */
    private static Set<String> names(Path game) {
        Set<String> names = new java.util.HashSet<>();
        names.add(System.getProperty("user.name", ""));
        for (String variable : List.of("USERNAME", "USER", "COMPUTERNAME", "HOSTNAME")) {
            String value = System.getenv(variable);
            if (value != null) {
                names.add(value);
            }
        }
        Path home = Path.of(System.getProperty("user.home", "")).getFileName();
        if (home != null) {
            names.add(home.toString());
        }
        Matcher player = PLAYER.matcher(System.getProperty("sun.java.command", ""));
        while (player.find()) {
            names.add(player.group(1));
        }
        for (String file : List.of("usercache.json", "ops.json", "whitelist.json")) {
            if (Files.isRegularFile(game.resolve(file))) {
                Matcher cached = CACHED.matcher(text(game.resolve(file)));
                while (cached.find()) {
                    names.add(cached.group(1));
                }
            }
        }
        names.removeIf(name -> NOBODY.contains(name.toLowerCase(Locale.ROOT)));
        return names;
    }

    private static List<String> mods() {
        try {
            List<String> mods = Services.PLATFORM.getLoadedModIds();
            return mods == null ? List.of() : mods.size() > MAX_MODS ? mods.subList(0, MAX_MODS) : mods;
        } catch (RuntimeException | LinkageError e) {
            return List.of(); // the loader doesn't know yet
        }
    }

    private Map<String, String> tags(List<String> mods) {
        Map<String, String> tags = new TreeMap<>();
        tags.put("edition", pack.edition());
        tags.put("pack_version", pack.version());
        tags.put("loader", Services.PLATFORM.getPlatformName().toLowerCase(Locale.ROOT));
        tags.put("loader_version", version(mods, "neoforge", "fabricloader", "forge"));
        tags.put("mc_version", version(mods, "minecraft"));
        tags.put("mc_side", Services.PLATFORM.isClient() ? "client" : "dedicated_server");
        tags.put("java", Integer.toString(Runtime.version().feature()));
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        tags.put("os", os.startsWith("windows") ? "windows" : os.startsWith("mac") ? "macos"
                : os.startsWith("linux") ? "linux" : "other");
        return tags;
    }

    private static String version(List<String> mods, String... ids) {
        for (String id : ids) {
            for (String mod : mods) {
                if (mod.startsWith(id + " ")) {
                    return mod.substring(id.length() + 1);
                }
            }
        }
        return "unknown";
    }

    private static String dsn() {
        String test = System.getProperty(TEST_DSN);
        if (test != null) {
            try {
                if ("127.0.0.1".equals(URI.create(test).getHost())) {
                    return test;
                }
            } catch (IllegalArgumentException e) {
                // not an address
            }
        }
        return DSN;
    }
}
