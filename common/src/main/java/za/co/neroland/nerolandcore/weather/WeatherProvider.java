package za.co.neroland.nerolandcore.weather;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * The mod that makes weather travel. It answers for the worlds it looks after, from a few numbers and without ever loading
 * a chunk, and never learns or says anything about a player.
 *
 * @since 1.46.0
 */
public interface WeatherProvider {

    /** Whether weather travels in this world. When not, {@link Weathers} answers from Minecraft's own weather. */
    boolean covers(Level level);

    /** How hard the wind blows to the east, where 1 is a gale. Below 0 it blows west. */
    float windX(Level level, double x, double z);

    /** How hard the wind blows to the south, where 1 is a gale. Below 0 it blows north. */
    float windZ(Level level, double x, double z);

    /** 0 to 1: how hard it rains or snows at a place. */
    float rain(Level level, double x, double z);

    /** 0 to 1: how dangerous the weather is at a place right now. */
    float storm(Level level, double x, double z);

    /** In how many ticks dangerous weather reaches a place: 0 while it is there, -1 when none is on its way. */
    int stormIn(ServerLevel level, double x, double z);

    /**
     * Brings a kind of weather over a place at once.
     *
     * @param kind  the provider's own name for it
     * @param ticks about how long it is to stay
     * @return whether it came
     */
    boolean start(ServerLevel level, BlockPos pos, Identifier kind, int ticks);
}
