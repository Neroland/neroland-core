package za.co.neroland.nerolandcore.energy;

import java.util.function.DoubleSupplier;
import java.util.function.LongUnaryOperator;

/**
 * The sums behind sharing energy with other mods, the same on every loader and in both directions. Pure Java.
 *
 * <p>A {@code ratio} is how many foreign units one unit of Nero energy is worth
 * ({@link EnergyConversions#neroToForgeRatio()}, 1 by default). With any other ratio some amounts do not divide evenly.
 * Every rounding here goes against the one who gains, so a transfer can lose a fraction of a unit but never makes
 * energy out of nothing.</p>
 */
public final class EnergyBridge {

    /** Takes away the error of floating point sums, far below one unit of energy. */
    private static final double ERROR = 1.0E-6;

    private EnergyBridge() {
    }

    /** Another mod's energy as a Nero storage, at the configured ratio. */
    public static NeroEnergyStorage asNero(ForeignEnergy foreign) {
        return asNero(foreign, EnergyConversions::neroToForgeRatio);
    }

    /** Another mod's energy as a Nero storage. */
    public static NeroEnergyStorage asNero(ForeignEnergy foreign, DoubleSupplier ratio) {
        return new Adapted(foreign, ratio);
    }

    /** Nero units as whole foreign units, rounded down: what to show of a stored amount or a capacity. */
    public static long toForeign(long nero, double ratio) {
        return ratio <= 0 ? 0 : floor(nero, ratio);
    }

    /**
     * Another mod offers {@code max} foreign units to a Nero storage.
     *
     * @param insertNero puts Nero units in and returns how many were taken
     * @return the foreign units used up
     */
    public static long receive(long max, double ratio, LongUnaryOperator insertNero) {
        if (max <= 0 || ratio <= 0) {
            return 0;
        }
        long offered = floor(max, 1 / ratio);
        long taken = offered <= 0 ? 0 : insertNero.applyAsLong(offered);
        return taken <= 0 ? 0 : Math.min(max, ceil(taken, ratio));
    }

    /**
     * Another mod asks a Nero storage for up to {@code max} foreign units.
     *
     * @param extractNero takes Nero units out and returns how many came
     * @return the foreign units handed over
     */
    public static long give(long max, double ratio, LongUnaryOperator extractNero) {
        if (max <= 0 || ratio <= 0) {
            return 0;
        }
        long wanted = floor(max, 1 / ratio);
        long got = wanted <= 0 ? 0 : extractNero.applyAsLong(wanted);
        return got <= 0 ? 0 : Math.min(max, floor(got, ratio));
    }

    private static long floor(long value, double factor) {
        return factor == 1 ? value : (long) Math.floor(value * factor + ERROR);
    }

    private static long ceil(long value, double factor) {
        return factor == 1 ? value : (long) Math.ceil(value * factor - ERROR);
    }

    private record Adapted(ForeignEnergy foreign, DoubleSupplier rate) implements NeroEnergyStorage {

        @Override
        public long getAmount() {
            return toNero(this.foreign.amount());
        }

        @Override
        public long getCapacity() {
            return toNero(this.foreign.capacity());
        }

        private long toNero(long units) {
            double ratio = this.rate.getAsDouble();
            return ratio <= 0 ? 0 : floor(units, 1 / ratio);
        }

        @Override
        public long insert(long maxAmount, boolean simulate) {
            double ratio = this.rate.getAsDouble();
            long offered = maxAmount <= 0 ? 0 : toForeign(maxAmount, ratio);
            long taken = offered <= 0 ? 0 : this.foreign.insert(offered, simulate);
            return taken <= 0 ? 0 : Math.min(maxAmount, ceil(taken, 1 / ratio));
        }

        @Override
        public long extract(long maxAmount, boolean simulate) {
            double ratio = this.rate.getAsDouble();
            long wanted = maxAmount <= 0 ? 0 : toForeign(maxAmount, ratio);
            if (wanted <= 0) {
                return 0;
            }
            if (ratio == 1) {
                return this.foreign.extract(wanted, simulate);
            }
            // Only take what makes whole Nero units, so nothing is left over and lost.
            long nero = Math.min(maxAmount, floor(this.foreign.extract(wanted, true), 1 / ratio));
            if (nero <= 0 || simulate) {
                return Math.max(0, nero);
            }
            return Math.min(nero, floor(this.foreign.extract(ceil(nero, ratio), false), 1 / ratio));
        }

        @Override
        public boolean canReceive() {
            return insert(smallest(), true) > 0;
        }

        @Override
        public boolean canExtract() {
            return extract(smallest(), true) > 0;
        }

        /** The fewest Nero units worth at least one foreign unit. */
        private long smallest() {
            double ratio = this.rate.getAsDouble();
            return ratio <= 0 ? 1 : Math.max(1, ceil(1, 1 / ratio));
        }
    }
}
