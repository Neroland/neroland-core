package za.co.neroland.nerolandcore.player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * Whether a player can't act right now: downed and waiting for help, for example. A mod that puts players in such a
 * state supplies the test, and a mod that lets players do something special (fly, dash, fire) asks first.
 *
 * <p>Ask on the server for every player, and on a client only for that client's own player. A supplier must answer on
 * both sides for those. Nothing is stored, and nobody is named.
 *
 * <p>Without a supplier every player can act. A supplier that fails counts as "can act", so a fault in one mod never
 * locks a player up in another.
 *
 * @since 1.46.0
 */
public final class Incapacity {

    private static final Map<String, Predicate<Player>> SOURCES = new ConcurrentHashMap<>();

    private Incapacity() {
    }

    /**
     * Supply a reason why players can't act. Call it once, at init; the same source replaces its own earlier test.
     *
     * @param source who says so, for example {@code "myparty:downed"}
     * @param test   answers fast and from memory, because it is asked every tick
     */
    public static void supply(String source, Predicate<Player> test) {
        SOURCES.put(source, test);
    }

    /** True while {@code player} can't act. */
    public static boolean of(Player player) {
        for (Predicate<Player> test : SOURCES.values()) {
            try {
                if (test.test(player)) {
                    return true;
                }
            } catch (RuntimeException failure) {
                ListenerGuard.report("Incapacity", test, failure);
            }
        }
        return false;
    }

    /** Forget every source: for tests. */
    static void clear() {
        SOURCES.clear();
    }
}
