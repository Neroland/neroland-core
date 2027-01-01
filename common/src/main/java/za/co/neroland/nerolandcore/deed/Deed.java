package za.co.neroland.nerolandcore.deed;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.Identifier;

/**
 * One thing a player did, as reported to {@link Deeds}.
 *
 * <p><b>Privacy (POPIA/GDPR).</b> {@code player} is personal data. A listener that keeps it needs erasure, export and a
 * retention limit, and must never log it or show it to somebody else without that player's consent. {@link #toString()}
 * leaves it out, so that a deed can't put a player in a log by accident.
 *
 * @param player        who did it
 * @param id            what was done, in the namespace of the mod that reports it (e.g. {@code neroruins:site_cleared})
 * @param amount        how many times, at least 1
 * @param durationTicks how long it took in ticks, or {@link #UNTIMED}
 * @since 1.42.0
 */
public record Deed(UUID player, Identifier id, int amount, long durationTicks) {

    /** The {@link #durationTicks} of a deed that nobody timed. */
    public static final long UNTIMED = 0L;

    public Deed {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(id, "id");
        if (amount < 1) {
            throw new IllegalArgumentException("A deed has an amount of at least 1");
        }
        durationTicks = Math.max(UNTIMED, durationTicks);
    }

    /** Whether the reporting mod measured how long it took. */
    public boolean timed() {
        return this.durationTicks > UNTIMED;
    }

    /** The deed without its player. */
    @Override
    public String toString() {
        return "Deed[" + this.id + " x" + this.amount + (timed() ? ", " + this.durationTicks + " ticks]" : "]");
    }
}
