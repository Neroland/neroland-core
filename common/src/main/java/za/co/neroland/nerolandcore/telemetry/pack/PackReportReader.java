package za.co.neroland.nerolandcore.telemetry.pack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import za.co.neroland.nerolandcore.telemetry.pack.PackReport.Frame;
import za.co.neroland.nerolandcore.telemetry.pack.PackReport.Problem;

/**
 * Reads what the game and the mod loaders left behind about a start that failed. Pure: text in, report out.
 * Returns {@code null} for everything that should not be sent.
 */
final class PackReportReader {

    private static final int MAX_FRAMES = 60;
    private static final int MAX_PROBLEMS = 6;
    private static final int MAX_MODS = 8;

    /** A line the loader itself logged as an error. Chat and other mods' lines never look like this. */
    private static final Pattern LOADER_FAILED = Pattern.compile("(?m)^\\[[^\\]\\n]+\\] \\[[^\\]\\n]+/(?:ERROR|FATAL)\\]"
            + "[^\\n]*?: (?:Incompatible mods found!|Missing or unsupported mandatory dependencies:|Failed to start FML: .*)$");
    /** NeoForge and Forge: {@code Mod ID: 'a', Requested by: 'b', Expected range: '*', Actual version: '[MISSING]'}. */
    private static final Pattern FML_MISSING = Pattern.compile("(?m)^\\s*Mod ID: '([\\w.-]+)', Requested by: '([\\w.-]+)', "
            + "Expected range: '([^'\\n]{0,60})', Actual version: '([^'\\n]{0,60})'");
    /** Fabric: {@code HARD_DEP smooth_swapping 2.0.0 {depends shwgconfig @ [*]}}. */
    private static final Pattern FABRIC_MISSING = Pattern.compile(
            "HARD_DEP\\w* ([\\w.-]+) [^\\s{]+ \\{(depends|breaks) ([\\w.-]+) @ \\[([^\\]\\n]{0,60})\\]");

    private static final Pattern DESCRIPTION = Pattern.compile("(?m)^Description: (.{1,200})$");
    /** What the game was doing when a crash can only be one of a start. */
    private static final Set<String> STARTING = Set.of("Bootstrap", "Initializing game",
            "Mod loading failures have occurred; consult the issue messages for more details");
    /** Signs in a crash report that a world was running. */
    private static final Pattern WORLD = Pattern.compile("(?m)^-- Affected level --|^\\s*Server Running: true"
            + "|^\\s*Player Count: [1-9]|^-- (?:Entity|Block entity|Block) being ticked --");

    private static final Pattern HEADER = Pattern.compile(
            "^(?:Caused by: )?((?:[A-Za-z_$][\\w$]*\\.)+[A-Za-z_$][\\w$]*)(?:: (.*))?$");
    private static final Pattern FRAME = Pattern.compile(
            "^\\s+at (?:[^\\s(]*/)?([\\w.$<>-]+)\\.([\\w$<>-]+)\\(([^():]*)(?::(\\d+))?\\)");
    private static final Pattern ENTRYPOINT = Pattern.compile("provided by '([\\w.-]+)'");
    private static final Pattern FAILED_MOD = Pattern.compile("(?m)^\\s*- .{1,100}? \\(([a-z][a-z0-9_.-]*)\\) ");
    private static final Pattern MIXIN_MOD = Pattern.compile("from mod ([\\w.-]+)");

    private static final Pattern NATIVE_FRAME = Pattern.compile("(?m)^# Problematic frame:\\s*\\n# (\\S)\\s+(.{1,200})$");
    private static final Pattern NATIVE_LIBRARY = Pattern.compile("\\[([\\w.+-]+)\\+0x[0-9a-f]+\\]");
    private static final Pattern NATIVE_SIGNAL = Pattern.compile("(?m)^#\\s+((?:SIG|EXCEPTION_)\\w+|Internal Error)");
    private static final Pattern NATIVE_JAVA = Pattern.compile("((?:[A-Za-z_$][\\w$]*\\.)+[\\w$<>]+)\\(");

    private final PackScrubber scrubber;

    PackReportReader(PackScrubber scrubber) {
        this.scrubber = scrubber;
    }

    /** A log: reported when the loader refused to start the game because of the mods it found. */
    PackReport log(String text, long time) {
        Matcher failed = LOADER_FAILED.matcher(text);
        if (!failed.find()) {
            return null;
        }
        Set<String> lines = new TreeSet<>();
        Set<String> missing = new TreeSet<>();
        Set<String> by = new TreeSet<>();
        Matcher m = FML_MISSING.matcher(text);
        while (m.find() && lines.size() < MAX_MODS) {
            boolean absent = "[MISSING]".equals(m.group(4));
            lines.add(m.group(2) + " needs " + m.group(1) + " " + m.group(3)
                    + (absent ? ", which is missing" : ", found " + m.group(4)));
            missing.add(m.group(1));
            by.add(m.group(2));
        }
        m = FABRIC_MISSING.matcher(text);
        while (m.find() && lines.size() < MAX_MODS) {
            lines.add(m.group(1) + ("breaks".equals(m.group(2)) ? " does not work with " : " needs ") + m.group(3)
                    + " " + m.group(4));
            missing.add(m.group(3));
            by.add(m.group(1));
        }
        Map<String, String> tags = new TreeMap<>();
        if (!lines.isEmpty()) {
            tags.put("missing_mod", list(missing));
            tags.put("needed_by", list(by));
            return new PackReport("startup", time,
                    List.of(new Problem("ModDependencyProblem", scrubber.scrub(String.join("; ", lines)), List.of())),
                    tags, List.of("mod-dependency", list(missing), list(by)));
        }
        // Another reason, such as a broken jar: the exception that follows the line.
        String rest = text.substring(failed.start());
        int exception = rest.indexOf("Failed to start FML: ");
        rest = exception >= 0 ? rest.substring(exception + "Failed to start FML: ".length())
                : rest.substring(Math.min(rest.length(), rest.indexOf('\n') + 1));
        return chain("startup", rest, time, tags);
    }

    /**
     * A crash report: only one from before a world was joined.
     *
     * @param joined whether a world had been joined when it was written, as far as is known
     */
    PackReport crash(String text, long time, boolean joined) {
        Matcher d = DESCRIPTION.matcher(text);
        if (!d.find() || WORLD.matcher(text).find()) {
            return null;
        }
        String description = d.group(1).trim();
        if (joined && !STARTING.contains(description)) {
            return null;
        }
        Map<String, String> tags = new TreeMap<>();
        tags.put("while", STARTING.contains(description) ? "starting" : "before_world");
        int end = text.indexOf("\nA detailed walkthrough", d.end());
        return chain("crash", text.substring(d.end(), end < 0 ? text.length() : end).strip(), time, tags);
    }

    /** The Java runtime's own crash file ({@code hs_err_pid}): only the library or method it died in. */
    PackReport nativeCrash(String text, long time) {
        Matcher frame = NATIVE_FRAME.matcher(text);
        if (!frame.find()) {
            return null;
        }
        Matcher signal = NATIVE_SIGNAL.matcher(text);
        String type = signal.find() ? signal.group(1) : "NativeCrash";
        Matcher library = NATIVE_LIBRARY.matcher(frame.group(2));
        Matcher java = NATIVE_JAVA.matcher(frame.group(2));
        String where = library.find() ? library.group(1) : java.find() ? java.group(1) : "unknown";
        if (where.startsWith("za.co.neroland.")) {
            return null;
        }
        where = scrubber.scrub(where);
        Map<String, String> tags = new TreeMap<>();
        tags.put("library", where);
        return new PackReport("native", time, List.of(new Problem(type, "Java stopped in " + where, List.of())), tags,
                List.of("native", type, where));
    }

    private PackReport chain(String kind, String text, long time, Map<String, String> tags) {
        List<Problem> problems = new ArrayList<>();
        String type = null;
        StringBuilder message = new StringBuilder();
        List<Frame> frames = new ArrayList<>();
        Set<String> mods = new TreeSet<>();
        boolean own = false;
        boolean mixin = false;
        for (String line : text.split("\\r?\\n", 2000)) {
            Matcher f = FRAME.matcher(line);
            Matcher h = HEADER.matcher(line);
            if (f.find()) {
                own |= f.group(1).startsWith("za.co.neroland.");
                if (type != null && frames.size() < MAX_FRAMES) {
                    frames.add(new Frame(f.group(1), f.group(2), f.group(3),
                            f.group(4) == null ? -1 : Integer.parseInt(f.group(4))));
                }
            } else if ((type == null || line.startsWith("Caused by: ")) && h.matches()) {
                if (type != null) {
                    problems.add(problem(type, message.toString(), frames));
                }
                type = h.group(1);
                mixin |= type.startsWith("org.spongepowered.asm.");
                message = new StringBuilder(h.group(2) == null ? "" : h.group(2));
                frames = new ArrayList<>();
            } else if (type != null && frames.isEmpty() && !line.isBlank() && !line.startsWith("[")
                    && !line.startsWith("\t... ")
                    && message.length() < 4 * PackScrubber.MAX_LENGTH) {
                message.append('\n').append(line.strip().startsWith("- ") ? line : line.strip());
            }
            if (type != null) {
                collect(ENTRYPOINT, line, mods);
                collect(FAILED_MOD, line, mods);
                if (mixin && frames.isEmpty()) {
                    collect(MIXIN_MOD, line, mods);
                }
            }
        }
        if (type == null) {
            return null;
        }
        problems.add(problem(type, message.toString(), frames));
        // The Nero mods report their own errors, so these would arrive twice. They leave out a mixin of another mod
        // that fails on top of them; that one is for the pack.
        boolean onlyOurs = !mods.isEmpty() && mods.stream().allMatch(id -> id.startsWith("nero"));
        if (onlyOurs || (own && (!mixin || mods.isEmpty()))) {
            return null;
        }
        if (!mods.isEmpty()) {
            tags.put("failed_mod", list(mods));
        }
        List<Problem> sent = problems.size() <= MAX_PROBLEMS ? problems
                : new ArrayList<>(problems.subList(0, MAX_PROBLEMS - 1));
        if (sent != problems) {
            sent.add(problems.get(problems.size() - 1)); // the root cause says the most
        }
        // The loader's own stack trace is the same whatever mod fails; the mod is what tells them apart.
        List<String> fingerprint = problems.size() == 1 && !mods.isEmpty() && type.endsWith("ModLoadingException")
                ? List.of("mod-loading", list(mods)) : List.of();
        return new PackReport(kind, time, sent, tags, fingerprint);
    }

    private Problem problem(String type, String message, List<Frame> frames) {
        // Messages of network errors are little more than an address.
        boolean network = type.startsWith("java.net.") || type.startsWith("javax.net.") || type.startsWith("io.netty.");
        return new Problem(type, network ? "" : scrubber.scrub(message), frames);
    }

    private static void collect(Pattern what, String line, Set<String> into) {
        Matcher m = what.matcher(line);
        while (m.find() && into.size() < MAX_MODS) {
            into.add(m.group(1));
        }
    }

    /** At most 200 characters, the longest tag Sentry takes. */
    private static String list(Set<String> ids) {
        String all = String.join(",", ids);
        return all.length() > 200 ? all.substring(0, 200) : all;
    }
}
