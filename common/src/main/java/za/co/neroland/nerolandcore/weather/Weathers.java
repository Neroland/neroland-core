package za.co.neroland.nerolandcore.weather;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * The weather at a place, for anything that cares: a ship in the wind, a ride that closes before a storm, people who go
 * indoors.
 *
 * <p>With a mod that makes weather travel, rain and storms have a place and a way. Without one the answers come from
 * Minecraft's own weather, which is the same everywhere in a world, and there is no wind. So ask here and never whether any
 * mod is installed.
 *
 * <p>Nothing here loads a chunk or knows a player. Questions may be asked on either side; {@link #start} and
 * {@link #stormIn} are for the server thread.
 *
 * @since 1.46.0
 */
public final class Weathers {

    private static volatile @Nullable WeatherProvider provider;

    private Weathers() {
    }

    /** Register the mod that makes weather travel. Call it once, at init. */
    public static void setProvider(@Nullable WeatherProvider newProvider) {
        provider = newProvider;
    }

    /** Whether weather travels in this world. Without that there is no wind and no warning. */
    public static boolean travels(Level level) {
        WeatherProvider current = provider;
        if (current == null) {
            return false;
        }
        try {
            return current.covers(level);
        } catch (RuntimeException failure) {
            ListenerGuard.report("Weathers", current, failure);
            return false;
        }
    }

    /** How hard the wind blows to the east, where 1 is a gale; below 0 it blows west. 0 without a provider. */
    public static float windX(Level level, double x, double z) {
        return ask(level, 0, current -> current.windX(level, x, z));
    }

    /** How hard the wind blows to the south, where 1 is a gale; below 0 it blows north. 0 without a provider. */
    public static float windZ(Level level, double x, double z) {
        return ask(level, 0, current -> current.windZ(level, x, z));
    }

    /** 0 to 1: how hard it rains or snows at a place. Whether it reaches the ground is up to the biome and a roof. */
    public static float rain(Level level, double x, double z) {
        return travels(level) ? share(ask(level, 0, current -> current.rain(level, x, z))) : share(level.getRainLevel(1));
    }

    /** 0 to 1: how dangerous the weather is at a place right now. Without a provider a thunderstorm is the only danger. */
    public static float storm(Level level, double x, double z) {
        return travels(level) ? share(ask(level, 0, current -> current.storm(level, x, z)))
                : share(level.getThunderLevel(1));
    }

    /** In how many ticks dangerous weather reaches a place: 0 while it is there, -1 when none is known to come. */
    public static int stormIn(ServerLevel level, double x, double z) {
        if (!travels(level)) {
            return storm(level, x, z) > 0.5F ? 0 : -1;
        }
        return (int) ask(level, -1, current -> current.stormIn(level, x, z));
    }

    /**
     * Brings a kind of weather over a place at once, such as {@code neroskies:thunderstorm}.
     *
     * @param ticks about how long it is to stay
     * @return whether it came; false without a provider or when it does not know the kind
     */
    public static boolean start(ServerLevel level, BlockPos pos, Identifier kind, int ticks) {
        return ask(level, 0, current -> current.start(level, pos, kind, ticks) ? 1 : 0) > 0;
    }

    static float share(float value) {
        return value > 0 ? Math.min(1, value) : 0;
    }

    private static float ask(Level level, float otherwise, Question question) {
        WeatherProvider current = provider;
        if (current == null || !travels(level)) {
            return otherwise;
        }
        try {
            float answer = question.ask(current);
            return Float.isFinite(answer) ? answer : otherwise;
        } catch (RuntimeException failure) {
            ListenerGuard.report("Weathers", current, failure);
            return otherwise;
        }
    }

    @FunctionalInterface
    private interface Question {
        float ask(WeatherProvider provider);
    }
}
