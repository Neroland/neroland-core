package za.co.neroland.nerolandcore.telemetry.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The files the reports keep, the pack's marker, and what goes over the wire. */
class PackReportStateTest {

    @TempDir
    Path config;

    @Test
    void nothingRunsWithoutTheMarker() throws IOException {
        assertNull(PackInfo.read(config));
        Files.writeString(config.resolve(PackInfo.FILE), "edition=fabric\nversion=0.1.3\n");
        assertEquals(new PackInfo("fabric", "0.1.3"), PackInfo.read(config));
        Files.writeString(config.resolve(PackInfo.FILE), "edition=fab ric\nversion=\n");
        assertNull(PackInfo.read(config));
    }

    @Test
    void thePlayersSwitchIsKept() throws IOException {
        PackReportState state = new PackReportState(config);
        assertTrue(state.enabled());
        assertTrue(Files.exists(config.resolve(PackReportState.SWITCH)));
        state.writeSwitch(false);
        assertFalse(new PackReportState(config).enabled());
        Files.writeString(config.resolve(PackReportState.SWITCH), "rubbish");
        assertFalse(state.enabled());
    }

    @Test
    void knowsWhenAWorldWasJoined() {
        PackReportState state = new PackReportState(config);
        state.scanned = 50;
        state.begin(100);
        state.join(200);
        state.begin(300);
        state.sent.add("a@1");
        state.save();
        PackReportState again = new PackReportState(config);
        again.load();
        assertEquals(50, again.scanned);
        assertEquals(List.of("a@1"), again.sent);
        assertFalse(again.joinedAt(150));
        assertTrue(again.joinedAt(200));
        assertFalse(again.joinedAt(400));
        assertTrue(again.joinedAt(50), "unknown counts as joined");
    }

    @Test
    void sendsAnEnvelopeSentryUnderstands() throws IOException {
        AtomicReference<String> body = new AtomicReference<>();
        AtomicReference<String> path = new AtomicReference<>();
        AtomicInteger code = new AtomicInteger(200);
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            path.set(exchange.getRequestURI().getPath());
            exchange.sendResponseHeaders(code.get(), -1);
            exchange.close();
        });
        server.start();
        try {
            String dsn = "http://key@127.0.0.1:" + server.getAddress().getPort() + "/42";
            PackReport report = new PackReport("crash", 0, List.of(
                    new PackReport.Problem("a.Outer", "o", List.of(new PackReport.Frame("m.In", "x", "In.java", 1),
                            new PackReport.Frame("m.Out", "y", "Out.java", -1))),
                    new PackReport.Problem("a.Cause", "c", List.of())), Map.of("failed_mod", "z"), List.of());
            JsonObject event = PackEnvelope.event(report, PackEnvelope.newId(), "neroland-2-fabric@1", "production",
                    Map.of("edition", "fabric"), List.of("z 1.0"));
            assertEquals(PackEnvelope.Answer.ARRIVED, PackEnvelope.send(dsn, event));
            assertEquals("/api/42/envelope/", path.get());
            String[] lines = body.get().split("\n");
            assertEquals(3, lines.length);
            assertEquals(lines[2].getBytes(StandardCharsets.UTF_8).length,
                    JsonParser.parseString(lines[1]).getAsJsonObject().get("length").getAsInt());
            JsonObject sent = JsonParser.parseString(lines[2]).getAsJsonObject();
            assertFalse(sent.has("user"));
            assertFalse(sent.has("server_name"));
            assertEquals("never", sent.getAsJsonObject("sdk").getAsJsonObject("settings").get("infer_ip").getAsString());
            var values = sent.getAsJsonObject("exception").getAsJsonArray("values");
            assertEquals("Cause", values.get(0).getAsJsonObject().get("type").getAsString());
            assertEquals("m.In", values.get(1).getAsJsonObject().getAsJsonObject("stacktrace").getAsJsonArray("frames")
                    .get(1).getAsJsonObject().get("module").getAsString());
            code.set(429);
            assertEquals(PackEnvelope.Answer.TRY_LATER, PackEnvelope.send(dsn, event));
            code.set(403);
            assertEquals(PackEnvelope.Answer.REFUSED, PackEnvelope.send(dsn, event));
        } finally {
            server.stop(0);
        }
    }
}
