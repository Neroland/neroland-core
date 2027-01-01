package za.co.neroland.nerolandcore.telemetry.pack;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Writes and sends one report in Sentry's envelope format. Sent by hand rather than through the Sentry library, so
 * that the caller knows whether it arrived and can keep it for the next start when it didn't.
 */
final class PackEnvelope {

    /** What the sender's answer means for the report. */
    enum Answer { ARRIVED, REFUSED, TRY_LATER }

    private PackEnvelope() {
    }

    /**
     * @param tags the facts of this installation (edition, loader, versions)
     * @param mods the installed mods, each as "id version"
     */
    static JsonObject event(PackReport report, String id, String release, String environment,
            Map<String, String> tags, List<String> mods) {
        JsonObject event = new JsonObject();
        event.addProperty("event_id", id);
        event.addProperty("timestamp", Instant.ofEpochMilli(report.time()).toString());
        event.addProperty("platform", "java");
        event.addProperty("level", "fatal");
        event.addProperty("release", release);
        event.addProperty("environment", environment);
        JsonObject allTags = new JsonObject();
        tags.forEach(allTags::addProperty);
        report.tags().forEach(allTags::addProperty);
        allTags.addProperty("kind", report.kind());
        event.add("tags", allTags);
        if (!report.fingerprint().isEmpty()) {
            JsonArray fingerprint = new JsonArray();
            report.fingerprint().forEach(fingerprint::add);
            event.add("fingerprint", fingerprint);
        }
        // Sentry wants the innermost cause first, and in each stack trace the outermost call first.
        JsonArray values = new JsonArray();
        for (int i = report.problems().size() - 1; i >= 0; i--) {
            values.add(exception(report.problems().get(i)));
        }
        JsonObject exception = new JsonObject();
        exception.add("values", values);
        event.add("exception", exception);
        JsonArray ids = new JsonArray();
        mods.forEach(ids::add);
        JsonObject loaded = new JsonObject();
        loaded.addProperty("count", mods.size());
        loaded.add("ids", ids);
        JsonObject contexts = new JsonObject();
        contexts.add("loaded_mods", loaded);
        event.add("contexts", contexts);
        JsonObject settings = new JsonObject();
        settings.addProperty("infer_ip", "never");
        JsonObject sdk = new JsonObject();
        sdk.addProperty("name", "neroland.pack");
        sdk.addProperty("version", "1.0.0");
        sdk.add("settings", settings);
        event.add("sdk", sdk);
        return event;
    }

    private static JsonObject exception(PackReport.Problem problem) {
        JsonObject value = new JsonObject();
        int dot = problem.type().lastIndexOf('.');
        value.addProperty("type", problem.type().substring(dot + 1));
        if (dot > 0) {
            value.addProperty("module", problem.type().substring(0, dot));
        }
        value.addProperty("value", problem.value());
        if (!problem.frames().isEmpty()) {
            JsonArray frames = new JsonArray();
            for (int i = problem.frames().size() - 1; i >= 0; i--) {
                PackReport.Frame frame = problem.frames().get(i);
                JsonObject f = new JsonObject();
                f.addProperty("module", frame.module());
                f.addProperty("function", frame.function());
                f.addProperty("filename", frame.file());
                if (frame.line() >= 0) {
                    f.addProperty("lineno", frame.line());
                }
                f.addProperty("in_app", inApp(frame.module()));
                frames.add(f);
            }
            JsonObject trace = new JsonObject();
            trace.add("frames", frames);
            value.add("stacktrace", trace);
        }
        return value;
    }

    /** Whether a class belongs to a mod rather than to Java, the game or a loader. */
    private static boolean inApp(String module) {
        for (String prefix : List.of("java.", "javax.", "jdk.", "sun.", "com.sun.", "com.mojang.", "net.minecraft.",
                "net.neoforged.", "net.minecraftforge.", "net.fabricmc.", "cpw.mods.", "org.spongepowered.asm.",
                "org.apache.", "com.google.", "io.netty.", "org.lwjgl.", "it.unimi.")) {
            if (module.startsWith(prefix)) {
                return false;
            }
        }
        return true;
    }

    /** @param dsn Sentry's address for the project: {@code https://key@host/project} */
    static Answer send(String dsn, JsonObject event) {
        try {
            URI address = URI.create(dsn);
            URI target = URI.create(address.getScheme() + "://" + address.getHost()
                    + (address.getPort() < 0 ? "" : ":" + address.getPort()) + "/api" + address.getPath() + "/envelope/");
            byte[] payload = event.toString().getBytes(StandardCharsets.UTF_8);
            JsonObject head = new JsonObject();
            head.add("event_id", event.get("event_id"));
            head.addProperty("sent_at", Instant.now().toString());
            JsonObject item = new JsonObject();
            item.addProperty("type", "event");
            item.addProperty("length", payload.length);
            HttpURLConnection connection = (HttpURLConnection) target.toURL().openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/x-sentry-envelope");
            connection.setRequestProperty("User-Agent", "neroland.pack/1.0.0");
            connection.setRequestProperty("X-Sentry-Auth", "Sentry sentry_version=7, sentry_client=neroland.pack/1.0.0, "
                    + "sentry_key=" + address.getUserInfo());
            try (OutputStream out = connection.getOutputStream()) {
                out.write((head + "\n" + item + "\n").getBytes(StandardCharsets.UTF_8));
                out.write(payload);
                out.write('\n');
            }
            int code = connection.getResponseCode();
            connection.disconnect();
            return code / 100 == 2 ? Answer.ARRIVED
                    : code == 429 || code >= 500 ? Answer.TRY_LATER : Answer.REFUSED;
        } catch (IOException | IllegalArgumentException e) {
            return Answer.TRY_LATER;
        }
    }

    static String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
