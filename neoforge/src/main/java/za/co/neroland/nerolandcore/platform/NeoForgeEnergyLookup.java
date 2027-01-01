package za.co.neroland.nerolandcore.platform;

//? if >=1.20.3 {
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
//? if >=1.21.9 {
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
//?} else {
/*import net.neoforged.neoforge.energy.IEnergyStorage;
*///?}

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

/**
 * NeoForge energy bridge. Owns the shared {@code nerolandcore:energy}
 * {@link BlockCapability} over {@link NeroEnergyStorage}; downstream mods register
 * their machine block-entities against {@link #ENERGY} during
 * {@code RegisterCapabilitiesEvent}. Registered via {@code META-INF/services}.
 *
 * <p>When a block exposes no Nero energy, the lookup falls back to the standard
 * NeoForge energy capability ({@code Capabilities.Energy.BLOCK}, Forge Energy) and
 * adapts it to {@link NeroEnergyStorage} ({@link NeoForgeEnergyHandlers}).
 * This is what lets Universal Pipes connect to — and batteries push into —
 * third-party FE blocks such as Energized Power cables and machines. The other way
 * round, {@code NeoForgeCommonEnergy} offers every Nero block on that capability.</p>
 */
public final class NeoForgeEnergyLookup implements EnergyLookup {

    /** The cross-mod Nero energy capability. Downstream machines register providers for it. */
    public static final BlockCapability<NeroEnergyStorage, Direction> ENERGY =
            BlockCapability.createSided(
                    Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "energy"),
                    NeroEnergyStorage.class);

    @Nullable
    @Override
    public NeroEnergyStorage find(Level level, BlockPos pos, @Nullable Direction side) {
        NeroEnergyStorage nero = level.getCapability(ENERGY, pos, side);
        if (nero != null) {
            return nero;
        }
        // Standard-FE fallback: adapt any third-party Forge Energy block to the Nero surface.
        //? if >=1.21.9 {
        EnergyHandler forgeEnergy = Capabilities.Energy.BLOCK.getCapability(level, pos, null, null, side);
        //?} else {
        /*IEnergyStorage forgeEnergy = Capabilities.EnergyStorage.BLOCK.getCapability(level, pos, null, null, side);
        *///?}
        return forgeEnergy == null ? null : NeoForgeEnergyHandlers.asNero(forgeEnergy);
    }
}
//?} else {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.CapabilityManager;
import net.neoforged.neoforge.common.capabilities.CapabilityToken;
import net.neoforged.neoforge.common.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;


public final class NeoForgeEnergyLookup implements EnergyLookup {


    public static final Capability<NeroEnergyStorage> ENERGY =
            CapabilityManager.get(new CapabilityToken<>() { });

    @Nullable
    @Override
    public NeroEnergyStorage find(Level level, BlockPos pos, @Nullable Direction side) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) {
            return null;
        }
        NeroEnergyStorage nero = be.getCapability(ENERGY, side).orElse(null);
        if (nero != null) {
            return nero;
        }
        // Standard-FE fallback: adapt any third-party Forge Energy block to the Nero surface.
        IEnergyStorage forgeEnergy = be.getCapability(Capabilities.ENERGY, side).orElse(null);
        return forgeEnergy == null ? null : NeoForgeEnergyHandlers.asNero(forgeEnergy);
    }
}
*///?}
