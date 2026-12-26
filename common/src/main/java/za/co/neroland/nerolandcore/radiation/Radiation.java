package za.co.neroland.nerolandcore.radiation;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * One place where every Nero mod asks how radioactive a place is, without naming the mod that made it so.
 *
 * <p>With no {@link RadiationProvider} registered every place reads 0. With several, the highest reading counts: they
 * do not add up. A provider that throws is skipped for that query and logged once, with its class name only.
 *
 * <p>Core stores nothing and nothing here is about a player: whether somebody is protected is for the mod that would
 * hurt them.
 *
 * @since 1.38.0
 */
public final class Radiation {

    /** Highest reading. */
    public static final int MAX_LEVEL = 100;

    /** Reading at or above which a place harms an unprotected body. */
    public static final int HARMFUL_LEVEL = 50;

    private static final List<RadiationProvider> PROVIDERS = new CopyOnWriteArrayList<>();
    private static final List<RadiationProvider> REPORTED = new CopyOnWriteArrayList<>();

    private Radiation() {
    }

    /** Registers a provider. Call once at init; registering the same instance twice is a no-op. */
    public static void register(RadiationProvider provider) {
        if (provider != null && !PROVIDERS.contains(provider)) {
            PROVIDERS.add(provider);
        }
    }

    /** Whether any provider is registered. */
    public static boolean active() {
        return !PROVIDERS.isEmpty();
    }

    /** Radiation at {@code pos}, 0 to {@link #MAX_LEVEL}. */
    public static int levelAt(ServerLevel level, BlockPos pos) {
        int highest = 0;
        for (RadiationProvider provider : PROVIDERS) {
            try {
                highest = Math.max(highest, Math.min(MAX_LEVEL, provider.levelAt(level, pos)));
            } catch (RuntimeException failure) {
                report(provider, failure);
            }
        }
        return highest;
    }

    /** Whether {@code pos} harms an unprotected body. */
    public static boolean harmful(ServerLevel level, BlockPos pos) {
        return levelAt(level, pos) >= HARMFUL_LEVEL;
    }

    /** Test seam: forgets every provider. */
    static void clearForTest() {
        PROVIDERS.clear();
        REPORTED.clear();
    }

    private static void report(RadiationProvider provider, RuntimeException failure) {
        if (!REPORTED.contains(provider)) {
            REPORTED.add(provider);
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Radiation provider {} failed ({}); skipping it",
                    provider.getClass().getName(), failure.getClass().getName());
        }
    }
}
