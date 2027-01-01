package za.co.neroland.nerolandcore.deed;

import net.minecraft.server.MinecraftServer;

/**
 * Hears every reported {@link Deed}. Runs on the server thread, inside the reporting mod's own call: be quick, and never
 * load a chunk.
 *
 * @since 1.42.0
 */
@FunctionalInterface
public interface DeedListener {

    void onDeed(MinecraftServer server, Deed deed);
}
