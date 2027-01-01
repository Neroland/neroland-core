package za.co.neroland.nerolandcore.telemetry.pack;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * The two small files of the reports in the config folder: the player's switch, which the pack never ships so that an
 * update can't turn it back on, and what was already looked at. Neither says anything about the player.
 */
final class PackReportState {

    static final String SWITCH = "neroland-2-reports.properties";
    static final String STATE = "neroland-2-reports-state.properties";

    private static final int MAX_SENT = 50;
    private static final int MAX_STARTS = 20;

    private final Path configDir;
    /** Files up to this time were looked at; 0 = this is the first start with reports. */
    long scanned;
    /** The last starts, the newest last: when each began, and when it joined a world (0 = it didn't). */
    private final List<long[]> starts = new ArrayList<>();
    final List<String> sent = new ArrayList<>();

    PackReportState(Path configDir) {
        this.configDir = configDir;
    }

    /** Whether the player lets reports out; writes the file with its explanation when it isn't there. */
    boolean enabled() {
        Path file = configDir.resolve(SWITCH);
        if (!Files.exists(file)) {
            writeSwitch(true);
            return true;
        }
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties values = new Properties();
            values.load(in);
            return Boolean.parseBoolean(values.getProperty("enabled", "false").trim());
        } catch (IOException | IllegalArgumentException e) {
            return false; // can't tell what the player wants
        }
    }

    void writeSwitch(boolean enabled) {
        write(SWITCH, """
                # Neroland 2 can report problems that keep the game from starting, so they can be fixed.
                # Sent: the error, the versions and the list of mods. Never sent: names, addresses, folders or worlds,
                # and nothing about another mod once you have joined a world.
                # Set to false to send nothing. Updates of the pack never change this file.
                enabled=%s
                """.formatted(enabled));
    }

    void load() {
        Properties values = new Properties();
        try (Reader in = Files.newBufferedReader(configDir.resolve(STATE), StandardCharsets.UTF_8)) {
            values.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return; // the first start, or a broken file: begin again
        }
        scanned = number(values.getProperty("scanned", "0"));
        for (String start : values.getProperty("starts", "").split(",")) {
            String[] times = start.trim().split("-");
            if (times.length == 2 && number(times[0]) > 0) {
                starts.add(new long[] {number(times[0]), number(times[1])});
            }
        }
        for (String key : values.getProperty("sent", "").split(",")) {
            if (!key.isBlank()) {
                sent.add(key.trim());
            }
        }
    }

    void save() {
        while (sent.size() > MAX_SENT) {
            sent.remove(0);
        }
        while (starts.size() > MAX_STARTS) {
            starts.remove(0);
        }
        String times = starts.stream().map(s -> s[0] + "-" + s[1]).collect(Collectors.joining(","));
        write(STATE, "# Written by Neroland Core: which problem reports were already looked at.\nscanned=" + scanned
                + "\nstarts=" + times + "\nsent=" + String.join(",", sent) + "\n");
    }

    void begin(long now) {
        starts.add(new long[] {now, 0});
    }

    /** This start joined a world. */
    void join(long now) {
        if (!starts.isEmpty()) {
            starts.get(starts.size() - 1)[1] = now;
        }
    }

    /** Whether a world had been joined at {@code time}; also true when that can't be told. */
    boolean joinedAt(long time) {
        for (int i = starts.size() - 1; i >= 0; i--) {
            long[] start = starts.get(i);
            if (start[0] <= time) {
                return start[1] > 0 && start[1] <= time;
            }
        }
        return true;
    }

    private static long number(String text) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void write(String name, String text) {
        Path target = configDir.resolve(name);
        Path part = configDir.resolve(name + ".part");
        try {
            Files.createDirectories(configDir);
            try (Writer out = Files.newBufferedWriter(part, StandardCharsets.UTF_8)) {
                out.write(text);
            }
            Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            // A folder that can't be written to: nothing is remembered, and nothing else may fail for it.
        }
    }
}
