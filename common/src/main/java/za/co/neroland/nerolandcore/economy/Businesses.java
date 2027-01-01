package za.co.neroland.nerolandcore.economy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * Lets a till of any mod (a restaurant, a ferry, a ride) pay a company instead of the player who owns it.
 *
 * <p><b>Choosing.</b> Offer the owner of the till {@link #of(UUID) their own companies} and keep the chosen account id
 * beside the owner. Only the owner may choose, and the choice goes when the owner changes or is erased.
 *
 * <p><b>Paying.</b> Pay {@link #payee(UUID, UUID)} through {@link CurrencyApi}. It is the company while that is open and
 * the owner still belongs to it, and the owner otherwise, so a closed company never swallows a payment. Another mod may
 * pay a company and can never spend its money.
 *
 * <p>Without a mod that keeps companies every answer is empty. Ask on the server thread only.
 *
 * @since 1.42.0
 */
public final class Businesses {

    private static volatile @Nullable BusinessProvider provider;

    private Businesses() {
    }

    /** Register the mod that keeps companies. Call it once, at init. */
    public static void setProvider(@Nullable BusinessProvider newProvider) {
        provider = newProvider;
    }

    /** Whether any mod keeps companies here. Without one, don't show the choice at all. */
    public static boolean available() {
        return provider != null;
    }

    /** The open companies {@code player} belongs to. */
    public static List<Business> of(UUID player) {
        BusinessProvider current = provider;
        if (current == null || player == null) {
            return List.of();
        }
        try {
            return List.copyOf(current.of(player));
        } catch (RuntimeException failure) {
            ListenerGuard.report("Businesses", current, failure);
            return List.of();
        }
    }

    /** The open company with this account, for showing its name. */
    public static Optional<Business> find(@Nullable UUID account) {
        BusinessProvider current = provider;
        if (current == null || account == null) {
            return Optional.empty();
        }
        try {
            return current.find(account);
        } catch (RuntimeException failure) {
            ListenerGuard.report("Businesses", current, failure);
            return Optional.empty();
        }
    }

    /** The company {@code owner} chose, while it is open and they still belong to it. */
    public static Optional<Business> chosen(@Nullable UUID owner, @Nullable UUID account) {
        if (owner == null || account == null) {
            return Optional.empty();
        }
        for (Business business : of(owner)) {
            if (business.account().equals(account)) {
                return Optional.of(business);
            }
        }
        return Optional.empty();
    }

    /**
     * Whom to pay for something {@code owner} sells.
     *
     * @param account the company the owner chose, or null when they keep the money themselves
     */
    public static UUID payee(UUID owner, @Nullable UUID account) {
        return chosen(owner, account).map(Business::account).orElse(owner);
    }

    /**
     * The choice after {@code current} when the owner steps through them with one button: first themselves, which is
     * null, then each of their companies, then themselves again.
     */
    public static @Nullable UUID next(UUID owner, @Nullable UUID current) {
        List<Business> all = of(owner);
        if (current == null) {
            return all.isEmpty() ? null : all.get(0).account();
        }
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).account().equals(current)) {
                return i + 1 < all.size() ? all.get(i + 1).account() : null;
            }
        }
        return null;
    }
}
