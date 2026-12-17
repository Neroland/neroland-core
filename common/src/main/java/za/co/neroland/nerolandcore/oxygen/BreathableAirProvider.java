package za.co.neroland.nerolandcore.oxygen;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import org.jetbrains.annotations.Nullable;

/**
 * The provider side of Core's breathable-air contract (since 1.36.0). A mod that decides where the air is
 * breathable (Nerospace, for its airless worlds) registers one with {@link BreathableAir#register}; every
 * other mod asks {@link BreathableAir} and never names the provider.
 *
 * <p>Pressure is on a 0 to {@link BreathableAir#MAX_PRESSURE} scale; {@link BreathableAir#BREATHABLE_PRESSURE}
 * and above is breathable without a suit. A provider answers for the dimensions it owns and returns
 * {@link BreathableAir#MAX_PRESSURE} (and {@code false} from {@link #airless}) everywhere else.
 *
 * <p>Supplies are bounded, expiring, position-centred air sources keyed by a caller-owned id. A source id
 * names a gameplay object (a machine at a position) and never a player: a provider may store it in world
 * data that has no erasure path.
 *
 * <p>Every method is called on the server thread and must not load or generate a chunk.
 */
public interface BreathableAirProvider {

    /** Whether this dimension has no breathable atmosphere of its own. */
    boolean airless(ServerLevel level);

    /**
     * Air pressure at {@code pos}, 0 to {@link BreathableAir#MAX_PRESSURE}.
     *
     * @param ignoredNamespace when not null, supplies whose source id is in this namespace are left out, so
     *                         a mod can ask "is there air here that I did not put there?"
     */
    int pressureAt(ServerLevel level, BlockPos pos, @Nullable String ignoredNamespace);

    /**
     * Registers or replaces the supply named {@code source}. Arguments are already checked against
     * {@link BreathableAir}'s bounds.
     *
     * @return whether the provider now holds that supply
     */
    boolean supply(ServerLevel level, Identifier source, BlockPos centre, int radius, int strength,
            long durationTicks);

    /** Withdraws the supply named {@code source}. Returns whether one was removed. */
    boolean withdraw(ServerLevel level, Identifier source);
}
