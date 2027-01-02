package za.co.neroland.nerolandcore.client.servers;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;

/**
 * Names the modpack's own server in the Discord status that Simple Discord Rich Presence shows. Any other server, and
 * a singleplayer world, stays unnamed. Off unless the pack ships its server file, see {@link PackServerList}.
 *
 * @since 1.45.0
 */
public final class PackServerPresence {

    private static final String KEY = "nerolandcore.presence.server";

    private PackServerPresence() {
    }

    /** {@code status} as it is, or with the server's name while the player is on the modpack's server. */
    public static String describe(String status) {
        try {
            ServerData current = Minecraft.getInstance().getCurrentServer();
            PackServer pack = current == null ? null : PackServerList.wanted();
            return pack == null || !pack.isAt(current.ip) ? status
                    : PackServer.fitPresence(I18n.get(KEY, status, pack.name()), status);
        } catch (RuntimeException failure) {
            return status; // A status line is never worth a crash in another mod.
        }
    }
}
