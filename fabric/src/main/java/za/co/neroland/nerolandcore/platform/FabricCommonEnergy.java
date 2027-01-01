package za.co.neroland.nerolandcore.platform;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import team.reborn.energy.api.EnergyStorage;

import za.co.neroland.nerolandcore.energy.EnergyBridge;
import za.co.neroland.nerolandcore.energy.EnergyConversions;
import za.co.neroland.nerolandcore.energy.ForeignEnergy;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
import za.co.neroland.nerolandcore.energy.PendingEnergy;

/**
 * Nero energy and the Team Reborn Energy API, the energy ("E") that Fabric mods share. Core's jar carries that API, as
 * every mod that uses it does, and Fabric loads the newest copy.
 *
 * <p>The only class that names it. Reach it through {@link FabricEnergyLookup}, which checks that the API is there: a
 * development run of another mod may have Core without the jars inside it.</p>
 */
final class FabricCommonEnergy {

    private FabricCommonEnergy() {
    }

    /**
     * Offers every block with Nero energy to other mods. The Nero mods do nothing for this: it goes by the energy they
     * register with Core. A block that offers the common energy itself keeps its own answer.
     */
    static void offerNeroBlocks() {
        EnergyStorage.SIDED.registerFallback((level, pos, state, blockEntity, side) -> {
            NeroEnergyStorage nero = FabricEnergyLookup.ENERGY.find(level, pos, state, blockEntity, side);
            return nero == null ? null : new NeroHandler(new PendingEnergy(nero, new Place(level, pos.immutable())));
        });
    }

    /** Another mod's block as a Nero storage. */
    @Nullable
    static NeroEnergyStorage find(Level level, BlockPos pos, @Nullable Direction side) {
        EnergyStorage found = EnergyStorage.SIDED.find(level, pos, side);
        return found == null ? null : EnergyBridge.asNero(new OtherMod(found));
    }

    private record Place(Level level, BlockPos pos) {
    }

    /** A simulated move is a transaction that is never committed. */
    private record OtherMod(EnergyStorage storage) implements ForeignEnergy {

        @Override
        public long amount() {
            return this.storage.getAmount();
        }

        @Override
        public long capacity() {
            return this.storage.getCapacity();
        }

        @Override
        public long insert(long max, boolean simulate) {
            if (!this.storage.supportsInsertion()) {
                return 0;
            }
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                long moved = this.storage.insert(max, transaction);
                if (!simulate) {
                    transaction.commit();
                }
                return moved;
            }
        }

        @Override
        public long extract(long max, boolean simulate) {
            if (!this.storage.supportsExtraction()) {
                return 0;
            }
            try (Transaction transaction = Transaction.openNested(Transaction.getCurrentUnsafe())) {
                long moved = this.storage.extract(max, transaction);
                if (!simulate) {
                    transaction.commit();
                }
                return moved;
            }
        }
    }

    /**
     * A Nero block for other mods. Energy moves once the transaction is final ({@link PendingEnergy}). It always says
     * that it may take and give, as the API asks when in doubt: some cables ask only once, and a full battery is not a
     * battery that takes nothing.
     */
    private static final class NeroHandler extends SnapshotParticipant<PendingEnergy.Snapshot>
            implements EnergyStorage {

        private final PendingEnergy energy;

        private NeroHandler(PendingEnergy energy) {
            this.energy = energy;
        }

        @Override
        public long insert(long max, TransactionContext transaction) {
            return EnergyBridge.receive(max, EnergyConversions.neroToForgeRatio(), nero -> {
                long room = this.energy.room(nero);
                if (room > 0) {
                    updateSnapshots(transaction);
                    this.energy.insert(room);
                }
                return room;
            });
        }

        @Override
        public long extract(long max, TransactionContext transaction) {
            return EnergyBridge.give(max, EnergyConversions.neroToForgeRatio(), nero -> {
                long available = this.energy.available(nero);
                if (available > 0) {
                    updateSnapshots(transaction);
                    this.energy.extract(available);
                }
                return available;
            });
        }

        @Override
        public long getAmount() {
            return EnergyBridge.toForeign(this.energy.amount(), EnergyConversions.neroToForgeRatio());
        }

        @Override
        public long getCapacity() {
            return EnergyBridge.toForeign(this.energy.capacity(), EnergyConversions.neroToForgeRatio());
        }

        @Override
        protected PendingEnergy.Snapshot createSnapshot() {
            return this.energy.snapshot();
        }

        @Override
        protected void readSnapshot(PendingEnergy.Snapshot snapshot) {
            this.energy.restore(snapshot);
        }

        @Override
        protected void onFinalCommit() {
            this.energy.commit();
        }
    }
}
