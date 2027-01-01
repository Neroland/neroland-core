package za.co.neroland.nerolandcore.platform;

import net.minecraftforge.energy.IEnergyStorage;

import za.co.neroland.nerolandcore.energy.EnergyBridge;
import za.co.neroland.nerolandcore.energy.EnergyConversions;
import za.co.neroland.nerolandcore.energy.ForeignEnergy;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

/** Turns Forge's common energy (FE) into Nero energy and the other way round. */
public final class ForgeEnergyHandlers {

    private ForgeEnergyHandlers() {
    }

    private static int clamp(long value) {
        return (int) Math.max(0, Math.min(Integer.MAX_VALUE, value));
    }

    /** Another mod's block as a Nero storage. */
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

    /** A Nero block for other mods. */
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
}
