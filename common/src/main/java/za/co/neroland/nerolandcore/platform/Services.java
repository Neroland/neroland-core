package za.co.neroland.nerolandcore.platform;

import java.util.ServiceLoader;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Loads loader-specific service implementations via {@link ServiceLoader}.
 *
 * <p>This is the lightweight, dependency-free alternative to Architectury's
 * {@code @ExpectPlatform}. Common code calls {@code Services.PLATFORM.xxx()};
 * the correct Fabric / Forge / NeoForge implementation is resolved at runtime
 * from the {@code META-INF/services} entry shipped in each loader module.
 *
 * <p>Additional seams (config, networking, registration) load through the same
 * {@link #load(Class)} helper — see {@code RegistrationProvider.Factory}.
 */
public final class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static final NetworkPlatform NETWORK = load(NetworkPlatform.class);

    private Services() {
    }

    /**
     * Resolves the capability seams now, during mod construction, instead of on first use.
     *
     * <p>{@link #PLATFORM} and {@link #NETWORK} load with this class, but the energy, fluid and gas seams keep
     * their instance on their own interface, so each stayed unresolved until gameplay first touched it.
     * {@link ServiceLoader} reads {@code META-INF/services} from the mod jar at that moment: if the jar was
     * replaced or moved while the server was running, the read threw out of a block-entity tick and stopped the
     * server (Sentry {@code MC-NEROLAND-CORE-11}). At startup the jar is still there.</p>
     *
     * <p>Called after registration, so the registry-facing seams keep their load order.</p>
     */
    public static void preload() {
        final Object[] resolved = {
            EnergyLookup.INSTANCE,
            FluidLookup.INSTANCE,
            GasLookup.INSTANCE,
        };
        NerolandCoreCommon.LOGGER.debug("[Neroland Core] {} capability seams resolved during init", resolved.length);
    }

    public static <T> T load(Class<T> clazz) {
        final T loaded = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException(
                        "No implementation found for service " + clazz.getName()));
        NerolandCoreCommon.LOGGER.debug("Loaded service {} -> {}",
                clazz.getSimpleName(), loaded.getClass().getName());
        return loaded;
    }
}
