package za.co.neroland.nerolandcore.economy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The mod that keeps companies, which is NeroEconomy. Core defines this and stores nothing. Other mods ask through
 * {@link Businesses}.
 *
 * @since 1.42.0
 */
public interface BusinessProvider {

    /** The open companies {@code player} belongs to, in an order that stays the same. Empty for a stranger. */
    List<Business> of(UUID player);

    /** The open company with this account, or empty when it has closed or never was one. */
    Optional<Business> find(UUID account);
}
