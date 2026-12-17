package za.co.neroland.nerolandcore.oxygen;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * The query side of Core's breathable-air contract (since 1.36.0): one place where every Nero mod asks
 * whether the air somewhere is breathable, and where a machine that makes air can supply it, without
 * naming the mod that owns the atmosphere.
 *
 * <p>With no {@link BreathableAirProvider} registered every dimension has air: {@link #airless} is false,
 * {@link #pressureAt} is {@link #MAX_PRESSURE} and {@link #supply} accepts nothing. A mod that consults this
 * therefore behaves exactly as before on a server without a planet mod.
 *
 * <p>With several providers, a dimension is airless if any provider says so, and the pressure at a position
 * is the highest any provider reports. A provider that throws is skipped for that query and logged once, with
 * its class name only.
 *
 * <p>Core stores nothing. Nothing here is player-keyed: supplies are named by machine, never by player.
 */
public final class BreathableAir {

    /** Highest pressure, on the same scale as Nerospace's oxygen field. */
    public static final int MAX_PRESSURE = 15;

    /** Pressure at or above which the air is breathable without a suit. */
    public static final int BREATHABLE_PRESSURE = 6;

    /** Largest supply radius, in blocks. */
    public static final int MAX_RADIUS = 64;

    /** Longest supply lifetime, one hour of ticks. A supply must be refreshed to last. */
    public static final long MAX_DURATION_TICKS = 20L * 60L * 60L;

    private static final List<BreathableAirProvider> PROVIDERS = new CopyOnWriteArrayList<>();
    private static final List<BreathableAirProvider> REPORTED = new CopyOnWriteArrayList<>();

    private BreathableAir() {
    }

    /** Registers a provider. Call once at init; registering the same instance twice is a no-op. */
    public static void register(BreathableAirProvider provider) {
        if (provider != null && !PROVIDERS.contains(provider)) {
            PROVIDERS.add(provider);
        }
    }

    /** Whether any provider is registered (a mod with airless worlds is present). */
    public static boolean active() {
        return !PROVIDERS.isEmpty();
    }

    /** Whether this dimension has no breathable atmosphere of its own. */
    public static boolean airless(ServerLevel level) {
        for (BreathableAirProvider provider : PROVIDERS) {
            try {
                if (provider.airless(level)) {
                    return true;
                }
            } catch (RuntimeException failure) {
                report(provider, failure);
            }
        }
        return false;
    }

    /** Air pressure at {@code pos}, 0 to {@link #MAX_PRESSURE}. */
    public static int pressureAt(ServerLevel level, BlockPos pos) {
        return pressureAt(level, pos, null);
    }

    /**
     * Air pressure at {@code pos}, leaving out supplies whose source id is in {@code ignoredNamespace}. Pass
     * your own mod id to ask whether there is air here that your machines did not put there.
     */
    public static int pressureAt(ServerLevel level, BlockPos pos, @Nullable String ignoredNamespace) {
        if (PROVIDERS.isEmpty()) {
            return MAX_PRESSURE;
        }
        int best = -1;
        for (BreathableAirProvider provider : PROVIDERS) {
            try {
                best = Math.max(best, clamp(provider.pressureAt(level, pos, ignoredNamespace)));
            } catch (RuntimeException failure) {
                report(provider, failure);
            }
        }
        // Every provider failed: answer as if none were registered rather than suffocate anyone.
        return best < 0 ? MAX_PRESSURE : best;
    }

    /** Whether the air at {@code pos} is breathable without a suit. */
    public static boolean breathable(ServerLevel level, BlockPos pos) {
        return pressureAt(level, pos) >= BREATHABLE_PRESSURE;
    }

    /** As {@link #breathable(ServerLevel, BlockPos)}, leaving out the supplies of {@code ignoredNamespace}. */
    public static boolean breathable(ServerLevel level, BlockPos pos, @Nullable String ignoredNamespace) {
        return pressureAt(level, pos, ignoredNamespace) >= BREATHABLE_PRESSURE;
    }

    /**
     * Supplies breathable air around {@code centre}: registers or replaces the supply named {@code source}
     * with every provider. Re-supplying the same id replaces it, so "this machine now makes N" is idempotent.
     *
     * @return whether any provider now holds the supply; false with no provider, with an argument out of
     *         bounds, or when every provider refused (for example, the centre's chunk is not loaded)
     */
    public static boolean supply(ServerLevel level, Identifier source, BlockPos centre, int radius, int strength,
            long durationTicks) {
        if (!validSupply(source, centre, radius, strength, durationTicks)) {
            return false;
        }
        boolean held = false;
        for (BreathableAirProvider provider : PROVIDERS) {
            try {
                held |= provider.supply(level, source, centre, radius, strength, durationTicks);
            } catch (RuntimeException failure) {
                report(provider, failure);
            }
        }
        return held;
    }

    /** Withdraws the supply named {@code source}. Returns whether any provider removed one. */
    public static boolean withdraw(ServerLevel level, Identifier source) {
        if (source == null) {
            return false;
        }
        boolean removed = false;
        for (BreathableAirProvider provider : PROVIDERS) {
            try {
                removed |= provider.withdraw(level, source);
            } catch (RuntimeException failure) {
                report(provider, failure);
            }
        }
        return removed;
    }

    /** Whether a supply's arguments are inside the contract's bounds. Pure. */
    public static boolean validSupply(@Nullable Identifier source, @Nullable BlockPos centre, int radius,
            int strength, long durationTicks) {
        return source != null && centre != null
                && radius >= 1 && radius <= MAX_RADIUS
                && strength >= 1 && strength <= MAX_PRESSURE
                && durationTicks >= 1 && durationTicks <= MAX_DURATION_TICKS;
    }

    /** Test seam: forgets every provider. */
    static void clearForTest() {
        PROVIDERS.clear();
        REPORTED.clear();
    }

    private static int clamp(int pressure) {
        return Math.max(0, Math.min(MAX_PRESSURE, pressure));
    }

    private static void report(BreathableAirProvider provider, RuntimeException failure) {
        if (!REPORTED.contains(provider)) {
            REPORTED.add(provider);
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Breathable-air provider {} failed ({}); skipping it",
                    provider.getClass().getName(), failure.getClass().getName());
        }
    }
}
