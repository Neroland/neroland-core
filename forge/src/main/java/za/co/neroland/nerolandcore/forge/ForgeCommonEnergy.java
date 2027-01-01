package za.co.neroland.nerolandcore.forge;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.AttachCapabilitiesEvent;
//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.listener.Priority;
//?} else {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
*///?}

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
import za.co.neroland.nerolandcore.platform.ForgeEnergyHandlers;
import za.co.neroland.nerolandcore.platform.ForgeEnergyLookup;

/**
 * Offers every Nero block that has Nero energy on Forge's common energy (FE), so that other mods' cables and
 * machines can fill and empty it. The Nero mods do nothing for this: it goes by the energy they register with Core. A
 * block that offers the common energy itself is asked first and keeps its own answer.
 */
final class ForgeCommonEnergy {

    private static final Identifier ID = Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "common_energy");

    private ForgeCommonEnergy() {
    }

    static void register() {
        //? if >=1.21.6 {
        AttachCapabilitiesEvent.BlockEntities.BUS.addListener(Priority.LOWEST, ForgeCommonEnergy::attach);
        //?} else {
        /*MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, EventPriority.LOWEST, ForgeCommonEnergy::attach);
        *///?}
    }

    //? if >=1.21.6 {
    private static void attach(AttachCapabilitiesEvent.BlockEntities event) {
    //?} else {
    /*private static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
    *///?}
        BlockEntity blockEntity = event.getObject();
        Identifier type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType());
        // Which block entities have energy is not known yet here, so every Nero mod's gets an offer.
        if (type != null && type.getNamespace().startsWith("nero")) {
            Offer offer = new Offer(blockEntity);
            event.addCapability(ID, offer);
            event.addListener(offer::invalidate);
        }
    }

    /** One block entity's offer. Asks for the Nero energy anew each time, because a side can be switched off. */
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
            if (capability != ForgeCapabilities.ENERGY) {
                return LazyOptional.empty();
            }
            LazyOptional<NeroEnergyStorage> nero = this.blockEntity.getCapability(ForgeEnergyLookup.ENERGY, side);
            if (!nero.isPresent()) {
                return LazyOptional.empty();
            }
            Side known = this.sides.get(side);
            if (known == null || known.nero() != nero) {
                LazyOptional<IEnergyStorage> common = nero.lazyMap(ForgeEnergyHandlers::asCommon);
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
