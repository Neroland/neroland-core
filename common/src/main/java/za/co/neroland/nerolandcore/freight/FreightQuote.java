package za.co.neroland.nerolandcore.freight;

import net.minecraft.resources.Identifier;

/**
 * What a provider offers for one run (Core 1.39.0).
 *
 * @param provider  the provider's id
 * @param ticks     how long the run takes, or {@link #NEXT_CARRIER} when the goods wait for a carrier that keeps
 *                  no timetable, such as a ship with a captain
 * @param maxStacks the most stacks one shipment may hold, at least 1
 */
public record FreightQuote(Identifier provider, long ticks, int maxStacks) {

    /** The goods leave with the next carrier that goes there; nobody can say when. */
    public static final long NEXT_CARRIER = -1L;

    public FreightQuote {
        ticks = ticks < 0 ? NEXT_CARRIER : ticks;
        maxStacks = Math.max(1, maxStacks);
    }

    /** Whether the run has a known length. */
    public boolean timed() {
        return this.ticks != NEXT_CARRIER;
    }
}
