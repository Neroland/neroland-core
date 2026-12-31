package za.co.neroland.nerolandcore.deed;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * The single entry point for deeds: things players do again and again. A progression gate opens once; a deed is reported
 * every time, so that another mod (NeroTrophies' seasons) can count it. Core passes it on and stores nothing, and with no
 * listener a report costs next to nothing.
 *
 * <p><b>Reporting.</b> Report where your mod already knows who did it, never the nearest player. Report the deed when it
 * is done, once, and never for a gallery, a demo world or a command. Reporting must not change what your mod does: a
 * report never throws and returns nothing. A deed id is a public contract, so never rename one.
 *
 * <p><b>Server thread only.</b> A report from another thread is dropped. A listener that throws is logged once, without
 * the deed, and skipped.
 *
 * @since 1.42.0
 */
public final class Deeds {

    private static final List<DeedListener> LISTENERS = new CopyOnWriteArrayList<>();

    private Deeds() {
    }

    /** Hear every deed from now on. Call it once, at init. */
    public static void listen(DeedListener listener) {
        LISTENERS.add(listener);
    }

    /** {@code player} did {@code id} once. */
    public static void report(ServerPlayer player, Identifier id) {
        report(player, id, 1);
    }

    /** {@code player} did {@code id} {@code amount} times. Less than one is no deed. */
    public static void report(ServerPlayer player, Identifier id, int amount) {
        report(player.level().getServer(), player.getUUID(), id, amount, Deed.UNTIMED);
    }

    /** {@code player} did {@code id} once, and it took {@code durationTicks}. */
    public static void reportTimed(ServerPlayer player, Identifier id, long durationTicks) {
        report(player.level().getServer(), player.getUUID(), id, 1, durationTicks);
    }

    /**
     * The same for a player who may be offline, such as the captain of a ship.
     *
     * @param durationTicks how long it took, or {@link Deed#UNTIMED}
     */
    public static void report(MinecraftServer server, UUID player, Identifier id, int amount, long durationTicks) {
        if (LISTENERS.isEmpty() || amount < 1 || server == null || !server.isSameThread()) {
            return;
        }
        dispatch(server, new Deed(player, id, amount, durationTicks));
    }

    static void dispatch(MinecraftServer server, Deed deed) {
        for (DeedListener listener : LISTENERS) {
            try {
                listener.onDeed(server, deed);
            } catch (RuntimeException failure) {
                ListenerGuard.report("Deeds", listener, failure);
            }
        }
    }

    /** Tests only: forget a listener again. */
    static void forget(DeedListener listener) {
        LISTENERS.remove(listener);
    }
}
