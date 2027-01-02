package za.co.neroland.nerolandcore.client.servers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.platform.Services;

/**
 * Puts the modpack's own server in the Multiplayer list. Off unless the pack ships
 * {@code config/nerolandcore/pack-server.json}; the rules are in {@link PackServer}. Nothing is sent anywhere: the
 * game itself contacts a listed server when the player opens the list. Client only.
 *
 * @since 1.42.0
 */
public final class PackServerList {

    private static final String WANTED = "pack-server.json";
    /** What was last put in the list, so that an entry the player deletes stays deleted. Packs must not ship it. */
    private static final String HANDLED = "pack-server-added.json";
    private static final long MAX_BYTES = 4096;
    /** An empty list is 19 bytes on disk; a larger file with nothing read from it could not be read. */
    private static final long EMPTY_LIST_BYTES = 64;

    @Nullable
    private static PackServer wanted;
    private static boolean wantedRead;

    private PackServerList() {
    }

    /** The modpack's server, read once; null when the pack has none. */
    @Nullable
    static synchronized PackServer wanted() {
        if (!wantedRead) {
            wantedRead = true;
            try {
                wanted = read(Services.PLATFORM.getConfigDir().resolve(NerolandCoreCommon.MOD_ID).resolve(WANTED));
            } catch (IOException unreadable) {
                wanted = null; // afterLoad has already said so in the log.
            }
        }
        return wanted;
    }

    /** Called when the game has read the player's list. {@code nothingRead}: it holds no entry, hidden ones included. */
    public static void afterLoad(ServerList list, boolean nothingRead) {
        try {
            Path folder = Services.PLATFORM.getConfigDir().resolve(NerolandCoreCommon.MOD_ID);
            PackServer wanted = read(folder.resolve(WANTED));
            if (wanted == null) {
                return;
            }
            PackServer handled = read(folder.resolve(HANDLED));
            if (wanted.equals(handled)) {
                return;
            }
            Path saved = Minecraft.getInstance().gameDirectory.toPath().resolve("servers.dat");
            if (nothingRead && Files.exists(saved) && Files.size(saved) > EMPTY_LIST_BYTES) {
                return; // Saving now would replace a list that the game could not read.
            }
            if (wanted.apply(handled, new Entries(list))) {
                list.save();
            }
            write(folder.resolve(HANDLED), wanted);
        } catch (IOException | RuntimeException failure) {
            NerolandCoreCommon.LOGGER.warn("Could not add the modpack's server to the Multiplayer list ({})",
                    failure.getClass().getSimpleName()); // The message may hold a path with the player's name.
        }
    }

    @Nullable
    private static PackServer read(Path file) throws IOException {
        if (!Files.isRegularFile(file) || Files.size(file) > MAX_BYTES) {
            return null;
        }
        return PackServer.parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    private static void write(Path file, PackServer server) throws IOException {
        Path temporary = file.resolveSibling(HANDLED + ".tmp");
        Files.write(temporary, server.toJson().getBytes(StandardCharsets.UTF_8));
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }

    private record Entries(ServerList list) implements PackServer.Listing {

        @Override
        public int size() {
            return this.list.size();
        }

        @Override
        public PackServer get(int index) {
            ServerData data = this.list.get(index);
            return new PackServer(data.name, data.ip);
        }

        @Override
        public void set(int index, PackServer server) {
            ServerData data = this.list.get(index);
            data.name = server.name();
            data.ip = server.address();
        }

        @Override
        public void add(PackServer server) {
            //? if >=1.20.2 {
            this.list.add(new ServerData(server.name(), server.address(), ServerData.Type.OTHER), false);
            //?} else {
            /*this.list.add(new ServerData(server.name(), server.address(), false), false);
            *///?}
        }
    }
}
