package za.co.neroland.nerolandcore.platform;

//? if >=1.21.9 {
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
//?} else {
/*import net.neoforged.neoforge.energy.IEnergyStorage;
*///?}

import za.co.neroland.nerolandcore.energy.EnergyBridge;
import za.co.neroland.nerolandcore.energy.EnergyConversions;
import za.co.neroland.nerolandcore.energy.ForeignEnergy;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;
//? if >=1.21.9 {
import za.co.neroland.nerolandcore.energy.PendingEnergy;
//?}

/** Turns NeoForge's common energy (FE) into Nero energy and the other way round. */
public final class NeoForgeEnergyHandlers {

    private NeoForgeEnergyHandlers() {
    }

    private static int clamp(long value) {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, value));
    }

    //? if >=1.21.9 {
    /** Another mod's block as a Nero storage. A simulated move is a transaction that is never committed. */
    public static NeroEnergyStorage asNero(EnergyHandler handler) {
        return EnergyBridge.asNero(new ForeignEnergy() {
            @Override
            public long amount() {
                return handler.getAmountAsLong();
            }

            @Override
            public long capacity() {
                return handler.getCapacityAsLong();
            }

            @Override
            public long insert(long max, boolean simulate) {
                try (Transaction transaction = Transaction.openRoot()) {
                    long moved = handler.insert(clamp(max), transaction);
                    if (!simulate) {
                        transaction.commit();
                    }
                    return moved;
                }
            }

            @Override
            public long extract(long max, boolean simulate) {
                try (Transaction transaction = Transaction.openRoot()) {
                    long moved = handler.extract(clamp(max), transaction);
                    if (!simulate) {
                        transaction.commit();
                    }
                    return moved;
                }
            }
        });
    }

    /** A Nero block for other mods. Energy moves once the transaction is final ({@link PendingEnergy}). */
    public static EnergyHandler asCommon(NeroEnergyStorage storage, Level level, BlockPos pos) {
        return new NeroHandler(new PendingEnergy(storage, new Place(level, pos.immutable())));
    }

    private record Place(Level level, BlockPos pos) {
    }

    private static final class NeroHandler extends SnapshotJournal<PendingEnergy.Snapshot> implements EnergyHandler {

        private final PendingEnergy energy;

        private NeroHandler(PendingEnergy energy) {
            this.energy = energy;
        }

        @Override
        public long getAmountAsLong() {
            return EnergyBridge.toForeign(this.energy.amount(), EnergyConversions.neroToForgeRatio());
        }

        @Override
        public long getCapacityAsLong() {
            return EnergyBridge.toForeign(this.energy.capacity(), EnergyConversions.neroToForgeRatio());
        }

        @Override
        public int insert(int max, TransactionContext transaction) {
            return (int) EnergyBridge.receive(max, EnergyConversions.neroToForgeRatio(), nero -> {
                long room = this.energy.room(nero);
                if (room > 0) {
                    updateSnapshots(transaction);
                    this.energy.insert(room);
                }
                return room;
            });
        }

        @Override
        public int extract(int max, TransactionContext transaction) {
            return (int) EnergyBridge.give(max, EnergyConversions.neroToForgeRatio(), nero -> {
                long available = this.energy.available(nero);
                if (available > 0) {
                    updateSnapshots(transaction);
                    this.energy.extract(available);
                }
                return available;
            });
        }

        @Override
        protected PendingEnergy.Snapshot createSnapshot() {
            return this.energy.snapshot();
        }

        @Override
        protected void revertToSnapshot(PendingEnergy.Snapshot snapshot) {
            this.energy.restore(snapshot);
        }

        @Override
        protected void onRootCommit(PendingEnergy.Snapshot original) {
            this.energy.commit();
        }
    }
    //?} else {
    /*// Another mod's block as a Nero storage.
    public static NeroEnergyStorage asNero(IEnergyStorage handler) {
        return EnergyBridge.asNero(new ForeignEnergy() {
            @Override
            public long amount() {
                return handler.getEnergyStored();
            }

            @Override
            public long capacity() {
                return handler.getMaxEnergyStored();
            }

            @Override
            public long insert(long max, boolean simulate) {
                return handler.receiveEnergy(clamp(max), simulate);
            }

            @Override
            public long extract(long max, boolean simulate) {
                return handler.extractEnergy(clamp(max), simulate);
            }
        });
    }

    // A Nero block for other mods.
    public static IEnergyStorage asCommon(NeroEnergyStorage storage) {
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int max, boolean simulate) {
                return (int) EnergyBridge.receive(max, EnergyConversions.neroToForgeRatio(),
                        nero -> storage.insert(nero, simulate));
            }

            @Override
            public int extractEnergy(int max, boolean simulate) {
                return (int) EnergyBridge.give(max, EnergyConversions.neroToForgeRatio(),
                        nero -> storage.extract(nero, simulate));
            }

            @Override
            public int getEnergyStored() {
                return clamp(EnergyBridge.toForeign(storage.getAmount(), EnergyConversions.neroToForgeRatio()));
            }

            @Override
            public int getMaxEnergyStored() {
                return clamp(EnergyBridge.toForeign(storage.getCapacity(), EnergyConversions.neroToForgeRatio()));
            }

            // "No" would mean never, and some cables ask only once. A full battery is not a battery that takes nothing.
            @Override
            public boolean canExtract() {
                return true;
            }

            @Override
            public boolean canReceive() {
                return true;
            }
        };
    }
    *///?}
}
