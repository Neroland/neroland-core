package za.co.neroland.nerolandcore.telemetry.pack;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;

/** Which edition and version of Neroland 2 this is, from the file the pack ships. */
record PackInfo(String edition, String version) {

    static final String FILE = "neroland-2-pack.properties";

    private static final Pattern EDITION = Pattern.compile("[a-z]{1,20}");
    private static final Pattern VERSION = Pattern.compile("[0-9A-Za-z.+-]{1,40}");

    /** {@code null} when this is not the Neroland 2 pack (no file, or one that makes no sense). */
    static PackInfo read(Path configDir) {
        Path file = configDir.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return null;
        }
        Properties values = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            values.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return null;
        }
        String edition = values.getProperty("edition", "").trim();
        String version = values.getProperty("version", "").trim();
        return EDITION.matcher(edition).matches() && VERSION.matcher(version).matches()
                ? new PackInfo(edition, version) : null;
    }
}
