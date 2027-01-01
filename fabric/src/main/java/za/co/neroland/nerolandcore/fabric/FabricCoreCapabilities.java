package za.co.neroland.nerolandcore.fabric;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;

import za.co.neroland.nerolandcore.platform.FabricEnergyLookup;
import za.co.neroland.nerolandcore.platform.FabricFluidHandlers;
import za.co.neroland.nerolandcore.platform.FabricFluidLookup;
import za.co.neroland.nerolandcore.platform.FabricGasLookup;
import za.co.neroland.nerolandcore.registry.ModBlockEntities;

/**
 * Fabric side of Core's capability seams: exposes the shared storage blocks'
 * energy / fluid / gas / item handlers on the cross-mod {@code nerolandcore:*}
 * {@code BlockApiLookup}s (and the standard Fabric {@code ItemStorage.SIDED}) so
 * any mod's pipes and machines interoperate with Core's Battery / Fluid Tank /
 * Gas Tank / Item Store. Called from {@link NerolandCoreFabric} after common init
 * has registered the block-entity types.
 */
public final class FabricCoreCapabilities {

    private FabricCoreCapabilities() {
    }

    public static void register() {
        // Energy — Battery (buffer) + Creative Battery (endless source).
        FabricEnergyLookup.ENERGY.registerForBlockEntity(
                (be, side) -> be.getEnergy(), ModBlockEntities.BATTERY.get());
        FabricEnergyLookup.ENERGY.registerForBlockEntity(
                (be, side) -> be.getEnergy(), ModBlockEntities.CREATIVE_BATTERY.get());
        // Every Nero block's energy, for the cables and machines of other mods.
        FabricEnergyLookup.offerNeroBlocks();

        // Fluid — Fluid Tank + Creative Fluid Tank.
        FabricFluidLookup.FLUID.registerForBlockEntity(
                (be, side) -> be.getTank(), ModBlockEntities.FLUID_TANK.get());
        FabricFluidLookup.FLUID.registerForBlockEntity(
                (be, side) -> be.getTank(), ModBlockEntities.CREATIVE_FLUID_TANK.get());
        // Also expose both tanks on the STANDARD Fabric fluid storage so third-party fluid pipes
        // and machines fill and drain them directly, the way the Item Store rides ItemStorage.SIDED.
        FluidStorage.SIDED.registerForBlockEntity(
                (be, side) -> FabricFluidHandlers.asFluidStorage(be.getTank()),
                ModBlockEntities.FLUID_TANK.get());
        FluidStorage.SIDED.registerForBlockEntity(
                (be, side) -> FabricFluidHandlers.asFluidStorage(be.getTank()),
                ModBlockEntities.CREATIVE_FLUID_TANK.get());

        // Gas — Gas Tank + Creative Gas Tank.
        FabricGasLookup.GAS.registerForBlockEntity(
                (be, side) -> be.getTank(), ModBlockEntities.GAS_TANK.get());
        FabricGasLookup.GAS.registerForBlockEntity(
                (be, side) -> be.getTank(), ModBlockEntities.CREATIVE_GAS_TANK.get());

        // Items — Item Store + Creative Item Store, via the standard Fabric Transfer API
        // (both are vanilla Containers, so they also interoperate with hoppers).
        ItemStorage.SIDED.registerForBlockEntity(
                (be, side) -> ContainerStorage.of(be, side), ModBlockEntities.ITEM_STORE.get());
        ItemStorage.SIDED.registerForBlockEntity(
                (be, side) -> ContainerStorage.of(be, side), ModBlockEntities.CREATIVE_ITEM_STORE.get());

        // Ore Reclaimer — input from the top and sides, output from the bottom.
        ItemStorage.SIDED.registerForBlockEntity(
                (be, side) -> ContainerStorage.of(be, side), ModBlockEntities.ORE_RECLAIMER.get());

        // Trash Can — bottomless void sink for items / fluid / gas.
        ItemStorage.SIDED.registerForBlockEntity(
                (be, side) -> ContainerStorage.of(be, side), ModBlockEntities.TRASH_CAN.get());
        FabricFluidLookup.FLUID.registerForBlockEntity(
                (be, side) -> be.getFluid(), ModBlockEntities.TRASH_CAN.get());
        FluidStorage.SIDED.registerForBlockEntity(
                (be, side) -> FabricFluidHandlers.asFluidStorage(be.getFluid()),
                ModBlockEntities.TRASH_CAN.get());
        FabricGasLookup.GAS.registerForBlockEntity(
                (be, side) -> be.getGas(), ModBlockEntities.TRASH_CAN.get());
    }
}
