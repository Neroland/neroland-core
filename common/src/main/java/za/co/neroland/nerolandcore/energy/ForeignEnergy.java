package za.co.neroland.nerolandcore.energy;

/**
 * One block's energy as another mod offers it through its loader's common energy system (Forge Energy on NeoForge and
 * Forge, the Team Reborn Energy API on Fabric), in that system's own units. Each loader wraps its own handler type in
 * one of these; {@link EnergyBridge#asNero} turns it into a {@link NeroEnergyStorage}.
 */
public interface ForeignEnergy {

    /** Energy stored, in foreign units. */
    long amount();

    /** Capacity, in foreign units. */
    long capacity();

    /** Put in up to {@code max} units. Returns how many were taken. */
    long insert(long max, boolean simulate);

    /** Take out up to {@code max} units. Returns how many came out. */
    long extract(long max, boolean simulate);
}
