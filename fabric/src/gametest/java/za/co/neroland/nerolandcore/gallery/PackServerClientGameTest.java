package za.co.neroland.nerolandcore.gallery;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerList;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.platform.Services;

/**
 * The pack server with the game's own server list and files: {@code :fabric:26.4.1:testPackServer}. Added once, follows
 * a new address, stays deleted, and nothing happens without the pack's file.
 */
@SuppressWarnings("UnstableApiUsage")
public final class PackServerClientGameTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Boolean.getBoolean("neroland.packserver.test")) {
            return;
        }
        context.runOnClient(client -> {
            try {
                check(client);
            } catch (IOException failure) {
                throw new UncheckedIOException(failure);
            }
        });
        System.out.println("[pack server] passed");
    }

    private static void check(Minecraft client) throws IOException {
        Path folder = Services.PLATFORM.getConfigDir().resolve(NerolandCoreCommon.MOD_ID);
        Path wanted = folder.resolve("pack-server.json");
        Path handled = folder.resolve("pack-server-added.json");
        Path saved = client.gameDirectory.toPath().resolve("servers.dat");
        for (Path file : new Path[] {wanted, handled, saved}) {
            Files.deleteIfExists(file);
        }
        Files.createDirectories(folder);
        same("", addresses(client));

        Files.writeString(wanted, "{\"name\": \"Pack\", \"address\": \"play.invalid\"}");
        same("play.invalid ", addresses(client));
        same("play.invalid ", addresses(client));

        Files.writeString(wanted, "{\"name\": \"Pack\", \"address\": \"new.invalid\"}");
        same("new.invalid ", addresses(client));

        ServerList list = load(client);
        list.remove(list.get(0));
        list.save();
        same("", addresses(client));

        // A list the game cannot read is left exactly as it is.
        Files.deleteIfExists(handled);
        byte[] broken = "not a server list ".repeat(20).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(saved, broken);
        load(client);
        same(true, java.util.Arrays.equals(broken, Files.readAllBytes(saved)));
        same(false, Files.exists(handled));
        for (Path file : new Path[] {wanted, saved}) {
            Files.deleteIfExists(file);
        }
    }

    private static ServerList load(Minecraft client) {
        ServerList list = new ServerList(client);
        list.load();
        return list;
    }

    private static String addresses(Minecraft client) {
        ServerList list = load(client);
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            all.append(list.get(i).ip).append(' ');
        }
        return all.toString();
    }

    private static void same(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }
}
