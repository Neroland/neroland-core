package za.co.neroland.nerolandcore.party;

import java.util.Set;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * Who plays together. Any mod can ask it, for example so that a turret or a beam spares the friends of whoever owns
 * it, or a shared challenge counts a whole party.
 *
 * <p>Without a mod that keeps parties nobody is in one. Ask on the server thread only.
 *
 * <p><b>Privacy (POPIA/GDPR).</b> Who somebody plays with is personal data. Use an answer and forget it: don't store,
 * log or send it, and never show it to anybody outside that party. Core stores nothing, and a name is never part of it.
 *
 * @since 1.46.0
 */
public final class Parties {

    private static volatile @Nullable PartyProvider provider;

    private Parties() {
    }

    /** Register the mod that keeps parties. Call it once, at init. */
    public static void setProvider(@Nullable PartyProvider newProvider) {
        provider = newProvider;
    }

    /** Whether any mod keeps parties here. */
    public static boolean available() {
        return provider != null;
    }

    /** The other members of {@code player}'s party, online or not. Empty when they are in no party. */
    public static Set<UUID> membersOf(MinecraftServer server, UUID player) {
        PartyProvider current = provider;
        if (current == null || player == null) {
            return Set.of();
        }
        try {
            return Set.copyOf(current.membersOf(server, player));
        } catch (RuntimeException failure) {
            ListenerGuard.report("Parties", current, failure);
            return Set.of();
        }
    }

    /** Whether two players are in the same party. Nobody is in a party with themselves. */
    public static boolean together(MinecraftServer server, @Nullable UUID one, @Nullable UUID other) {
        return one != null && other != null && !one.equals(other) && membersOf(server, one).contains(other);
    }
}
