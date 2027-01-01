package za.co.neroland.nerolandcore.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

/**
 * Query side of the energy seam: find the {@link NeroEnergyStorage} exposed by the
 * block at {@code pos} on {@code side}. Each loader implements it over its own
 * lookup mechanism (NeoForge {@code BlockCapability}, Fabric {@code BlockApiLookup},
 * Forge capability) and owns the shared {@code nerolandcore:energy} capability
 * object that downstream machines register their block-entities against — so Nero
 * machines across mods interoperate on one energy surface. Resolved via
 * {@link Services}.
 *
 * <p>A block without Nero energy is asked for its loader's common energy next (NeoForge
 * {@code Capabilities.Energy.BLOCK}, Forge {@code ForgeCapabilities.ENERGY}, Fabric's Team
 * Reborn Energy API) and adapted through {@code EnergyBridge}, so pipes, batteries and
 * side-config auto-eject reach other mods' blocks too. The other way round, every block a
 * Nero mod registers here is offered on that common energy by Core, so other mods' cables
 * and machines reach it; a mod has nothing to do for that, and its own registration on the
 * common energy always wins.</p>
 */
public interface EnergyLookup {

    EnergyLookup INSTANCE = Services.load(EnergyLookup.class);

    @Nullable
    NeroEnergyStorage find(Level level, BlockPos pos, @Nullable Direction side);
}
