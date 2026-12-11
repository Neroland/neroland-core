package za.co.neroland.nerolandcore.registry;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentType;
//?}
import net.minecraft.core.registries.Registries;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;
import za.co.neroland.nerolandcore.sideconfig.ConfiguratorState;

/**
 * Neroland Core's item data components, registered cross-loader through the {@link RegistrationProvider}
 * seam over the vanilla data-component registry. Before 1.20.5 there is no such registry: each component is
 * a {@code LegacyItemComponent} stored under its id in the stack's NBT instead.
 *
 * <p>The network stream codec is derived from the persistent codec by the builder, so a component syncs
 * with its stack. Read and write the Configurator's state through
 * {@link za.co.neroland.nerolandcore.sideconfig.ConfiguratorItem}'s helpers rather than through this class.
 *
 * @since 1.33.0
 */
public final class ModDataComponents {

    //? if >=1.20.5 {
    public static final RegistrationProvider<DataComponentType<?>> COMPONENTS =
            RegistrationProvider.get(Registries.DATA_COMPONENT_TYPE, NerolandCoreCommon.MOD_ID);
    //?}

    /** {@code nerolandcore:configurator_state}: the Configurator's mode, channel, clipboard and pending link. */
    //? if >=1.20.5 {
    public static final RegistryEntry<DataComponentType<ConfiguratorState>> CONFIGURATOR_STATE =
            COMPONENTS.register("configurator_state", key -> DataComponentType.<ConfiguratorState>builder()
                    .persistent(ConfiguratorState.CODEC)
                    .build());
    //?} else {
    /*public static final LegacyItemComponent<ConfiguratorState> CONFIGURATOR_STATE =
            new LegacyItemComponent<>(NerolandCoreCommon.MOD_ID + ":configurator_state", ConfiguratorState.CODEC);
    *///?}

    private ModDataComponents() {
    }

    /** Force class-load so the static registrations run (eager on Fabric). */
    public static void init() {
    }
}
