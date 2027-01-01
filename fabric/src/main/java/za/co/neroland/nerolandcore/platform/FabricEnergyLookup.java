package za.co.neroland.nerolandcore.platform;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

/**
 * Fabric energy bridge. Owns the shared {@code nerolandcore:energy}
 * {@link BlockApiLookup} over {@link NeroEnergyStorage}; downstream mods register
 * their machine block-entities against {@link #ENERGY}. Registered via
 * {@code META-INF/services}.
 *
 * <p>When a block exposes no Nero energy, the lookup falls back to the Team Reborn Energy API, the energy most Fabric
 * mods share, so Universal Pipes connect to — and batteries push into — blocks such as Energized Power's cables and
 * machines. The other way round, every Nero block is offered on that API ({@link #offerNeroBlocks()}).</p>
 */
public final class FabricEnergyLookup implements EnergyLookup {

    /** The cross-mod Nero energy lookup. Downstream machines register providers for it. */
    public static final BlockApiLookup<NeroEnergyStorage, Direction> ENERGY =
            BlockApiLookup.get(
                    Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "energy"),
                    NeroEnergyStorage.class, Direction.class);

    /** Whether the energy API that other Fabric mods use is there (see {@link FabricCommonEnergy}). */
    private static final boolean COMMON_ENERGY = FabricLoader.getInstance().isModLoaded("team_reborn_energy");

    /** Lets other mods' cables and machines fill and empty every block with Nero energy. Called once at start-up. */
    public static void offerNeroBlocks() {
        if (COMMON_ENERGY) {
            FabricCommonEnergy.offerNeroBlocks();
        }
    }

    @Nullable
    @Override
    public NeroEnergyStorage find(Level level, BlockPos pos, @Nullable Direction side) {
        NeroEnergyStorage nero = ENERGY.find(level, pos, side);
        return nero != null || !COMMON_ENERGY ? nero : FabricCommonEnergy.find(level, pos, side);
    }
}
