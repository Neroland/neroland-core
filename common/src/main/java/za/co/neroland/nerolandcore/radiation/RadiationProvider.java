package za.co.neroland.nerolandcore.radiation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * Implemented by a mod that makes places radioactive, and registered with {@link Radiation#register}.
 *
 * <p>The answer is about the place alone: never about a player, their suit or what they carry. It must not load or
 * generate a chunk; answer 0 for a place that is not loaded, unless the whole dimension is radioactive.
 *
 * @since 1.38.0
 */
@FunctionalInterface
public interface RadiationProvider {

    /** Radiation at {@code pos}, 0 to {@link Radiation#MAX_LEVEL}. Called on the server thread. */
    int levelAt(ServerLevel level, BlockPos pos);
}
