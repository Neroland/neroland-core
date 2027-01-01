package za.co.neroland.nerolandcore.economy;

import java.util.Objects;
import java.util.UUID;

/**
 * A company that players run together, as another mod may see it: an account that can be paid, and a name to show.
 * Nothing here says who owns it, who works there or what it has.
 *
 * <p>The name was written by a player. Show it to players, and never log it or put it in telemetry, an alert or a push.
 *
 * @param account the id to pay through {@link CurrencyApi}; it is never a player's id
 * @param name    the company's name as it is now; ask again instead of keeping it
 * @since 1.42.0
 */
public record Business(UUID account, String name) {

    public Business {
        Objects.requireNonNull(account, "account");
        Objects.requireNonNull(name, "name");
    }

    /** Without the name, so that a stray log line gives nothing away. */
    @Override
    public String toString() {
        return "Business[" + account + "]";
    }
}
