package za.co.neroland.nerolandcore.neoforge;

//? if >=1.20.3 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
import za.co.neroland.nerolandcore.platform.NeoForgeEnergyHandlers;
import za.co.neroland.nerolandcore.platform.NeoForgeEnergyLookup;

/**
 * Offers every Nero block that has Nero energy on NeoForge's common energy (FE), so that other mods' cables and
 * machines can fill and empty it. The Nero mods do nothing for this: it goes by the energy they register with Core. A
 * block that offers the common energy itself is asked first and keeps its own answer.
 */
final class NeoForgeCommonEnergy {

    private NeoForgeCommonEnergy() {
    }

    static void register(IEventBus modEventBus) {
        // Last of all, once every mod has said which of its blocks have energy.
        modEventBus.addListener(EventPriority.LOWEST, NeoForgeCommonEnergy::offer);
    }

    private static void offer(RegisterCapabilitiesEvent event) {
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!event.isBlockRegistered(NeoForgeEnergyLookup.ENERGY, block)) {
                continue;
            }
            //? if >=1.21.9 {
            if (!event.isBlockRegistered(Capabilities.Energy.BLOCK, block)) {
                event.registerBlock(Capabilities.Energy.BLOCK, (level, pos, state, blockEntity, side) -> {
                    NeroEnergyStorage nero =
                            NeoForgeEnergyLookup.ENERGY.getCapability(level, pos, state, blockEntity, side);
                    return nero == null ? null : NeoForgeEnergyHandlers.asCommon(nero, level, pos);
                }, block);
            }
            //?} else {
            /*if (!event.isBlockRegistered(Capabilities.EnergyStorage.BLOCK, block)) {
                event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> {
                    NeroEnergyStorage nero =
                            NeoForgeEnergyLookup.ENERGY.getCapability(level, pos, state, blockEntity, side);
                    return nero == null ? null : NeoForgeEnergyHandlers.asCommon(nero);
                }, block);
            }
            *///?}
        }
    }
}
//?} else {
/*import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.capabilities.Capabilities;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.util.LazyOptional;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.AttachCapabilitiesEvent;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
import za.co.neroland.nerolandcore.platform.NeoForgeEnergyHandlers;
import za.co.neroland.nerolandcore.platform.NeoForgeEnergyLookup;

final class NeoForgeCommonEnergy {

    private static final ResourceLocation ID = new ResourceLocation(NerolandCoreCommon.MOD_ID, "common_energy");

    private NeoForgeCommonEnergy() {
    }

    static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addGenericListener(BlockEntity.class, EventPriority.LOWEST, NeoForgeCommonEnergy::attach);
    }

    private static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();
        ResourceLocation type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType());
        // Which block entities have energy is not known yet here, so every Nero mod's gets an offer.
        if (type != null && type.getNamespace().startsWith("nero")) {
            Offer offer = new Offer(blockEntity);
            event.addCapability(ID, offer);
            event.addListener(offer::invalidate);
        }
    }

    // One block entity's offer. Asks for the Nero energy anew each time, because a side can be switched off.
    private static final class Offer implements ICapabilityProvider {

        private final BlockEntity blockEntity;
        private final Map<Direction, Side> sides = new HashMap<>();

        private Offer(BlockEntity blockEntity) {
            this.blockEntity = blockEntity;
        }

        private record Side(LazyOptional<NeroEnergyStorage> nero, LazyOptional<IEnergyStorage> common) {
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            // Every other capability is passed by, so that asking for the Nero energy below never comes back here.
            if (capability != Capabilities.ENERGY) {
                return LazyOptional.empty();
            }
            LazyOptional<NeroEnergyStorage> nero = this.blockEntity.getCapability(NeoForgeEnergyLookup.ENERGY, side);
            if (!nero.isPresent()) {
                return LazyOptional.empty();
            }
            Side known = this.sides.get(side);
            if (known == null || known.nero() != nero) {
                LazyOptional<IEnergyStorage> common = nero.lazyMap(NeoForgeEnergyHandlers::asCommon);
                nero.addListener(gone -> common.invalidate());
                known = new Side(nero, common);
                this.sides.put(side, known);
            }
            return known.common().cast();
        }

        private void invalidate() {
            this.sides.values().forEach(side -> side.common().invalidate());
            this.sides.clear();
        }
    }
}
*///?}
