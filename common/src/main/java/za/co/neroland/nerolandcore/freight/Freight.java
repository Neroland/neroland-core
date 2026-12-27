package za.co.neroland.nerolandcore.freight;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Core's freight contract (since 1.39.0): one place to ask "can anything carry goods from here to there?" without
 * naming the mod that owns the trains, rockets or ships.
 *
 * <pre>{@code
 * for (FreightQuote quote : Freight.quotes(server, from, to)) { ... }        // best first
 * Optional<FreightTicket> ticket = Freight.ship(server, quote.provider(), from, to, goods);
 * // when present the goods now belong to the provider: clear your own copy and save the ticket
 * if (Freight.status(server, ticket).state().collectable()) {
 *     List<ItemStack> goods = Freight.collect(server, ticket);               // yours again, exactly once
 * }
 * }</pre>
 *
 * <p>With no {@link FreightProvider} registered there are no quotes, so a caller needs a way of its own or simply
 * can't ship. A provider that throws is treated as having refused, and is logged once by class name. Core moves
 * nothing and stores nothing, and no player appears anywhere in the contract. Server thread only.
 */
public final class Freight {

    /** Timed runs first, quickest first; then runs that wait for a carrier; then by id, so the order is stable. */
    static final Comparator<FreightQuote> BEST_FIRST = Comparator
            .comparing((FreightQuote quote) -> !quote.timed())
            .thenComparingLong(FreightQuote::ticks)
            .thenComparing(quote -> quote.provider().toString());

    private static final List<FreightProvider> PROVIDERS = new CopyOnWriteArrayList<>();
    private static final List<FreightProvider> REPORTED = new CopyOnWriteArrayList<>();

    private Freight() {
    }

    /** Registers a provider. Call once at init; a second provider with the same id is ignored. */
    public static void register(FreightProvider provider) {
        if (provider != null && provider(provider.id()) == null) {
            PROVIDERS.add(provider);
        }
    }

    /** Whether any provider is registered. */
    public static boolean active() {
        return !PROVIDERS.isEmpty();
    }

    /** The lang key of a provider's name, or empty when it is not installed. */
    public static Optional<String> nameKey(Identifier provider) {
        FreightProvider found = provider(provider);
        return found == null ? Optional.empty() : Optional.of(found.nameKey());
    }

    /** Every way to go from one place to the other, best first. */
    public static List<FreightQuote> quotes(MinecraftServer server, FreightPlace from, FreightPlace to) {
        List<FreightQuote> quotes = new ArrayList<>();
        for (FreightProvider provider : PROVIDERS) {
            quote(server, provider, from, to).ifPresent(quotes::add);
        }
        quotes.sort(BEST_FIRST);
        return List.copyOf(quotes);
    }

    /**
     * Hands goods to a provider, all or nothing.
     *
     * @param goods whole stacks, none empty or over its own stack size; copied, so the caller's list stays as it is
     * @return the ticket when the provider now holds the goods and the caller must drop its own copy; empty when it
     *         refused and nothing changed
     */
    public static Optional<FreightTicket> ship(MinecraftServer server, Identifier provider, FreightPlace from,
            FreightPlace to, List<ItemStack> goods) {
        FreightProvider found = provider(provider);
        if (found == null || !wholeStacks(goods)) {
            return Optional.empty();
        }
        Optional<FreightQuote> quote = quote(server, found, from, to);
        if (quote.isEmpty() || goods.size() > quote.get().maxStacks()) {
            return Optional.empty();
        }
        try {
            OptionalLong number = found.accept(server, from, to, copyOf(goods));
            return number.isPresent()
                    ? Optional.of(new FreightTicket(found.id(), number.getAsLong())) : Optional.empty();
        } catch (RuntimeException failure) {
            report(found, failure);
            return Optional.empty();
        }
    }

    /** Where a shipment is; {@link FreightStatus#UNKNOWN} when its provider is missing or does not know it. */
    public static FreightStatus status(MinecraftServer server, FreightTicket ticket) {
        FreightProvider found = provider(ticket.provider());
        if (found != null) {
            try {
                return found.status(server, ticket.number());
            } catch (RuntimeException failure) {
                report(found, failure);
            }
        }
        return FreightStatus.UNKNOWN;
    }

    /** Takes the goods of an arrived or returned shipment; empty when there is nothing to take. */
    public static List<ItemStack> collect(MinecraftServer server, FreightTicket ticket) {
        FreightProvider found = provider(ticket.provider());
        if (found != null) {
            try {
                return found.collect(server, ticket.number());
            } catch (RuntimeException failure) {
                report(found, failure);
            }
        }
        return List.of();
    }

    /** Calls back a shipment that has not left yet. */
    public static boolean recall(MinecraftServer server, FreightTicket ticket) {
        FreightProvider found = provider(ticket.provider());
        if (found != null) {
            try {
                return found.recall(server, ticket.number());
            } catch (RuntimeException failure) {
                report(found, failure);
            }
        }
        return false;
    }

    /** Whether a list can be shipped: at least one stack, none empty, none over its own stack size. */
    static boolean wholeStacks(List<ItemStack> goods) {
        return !goods.isEmpty() && goods.stream()
                .allMatch(stack -> !stack.isEmpty() && stack.getCount() <= stack.getMaxStackSize());
    }

    static List<ItemStack> copyOf(List<ItemStack> goods) {
        return goods.stream().map(ItemStack::copy).toList();
    }

    /** Test seam: forgets every provider. */
    static void clearForTest() {
        PROVIDERS.clear();
        REPORTED.clear();
    }

    private static Optional<FreightQuote> quote(MinecraftServer server, FreightProvider provider, FreightPlace from,
            FreightPlace to) {
        try {
            return provider.quote(server, from, to);
        } catch (RuntimeException failure) {
            report(provider, failure);
            return Optional.empty();
        }
    }

    private static @Nullable FreightProvider provider(Identifier id) {
        for (FreightProvider provider : PROVIDERS) {
            if (provider.id().equals(id)) {
                return provider;
            }
        }
        return null;
    }

    private static void report(FreightProvider provider, RuntimeException failure) {
        if (!REPORTED.contains(provider)) {
            REPORTED.add(provider);
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Freight provider {} failed ({}); skipping it",
                    provider.getClass().getName(), failure.getClass().getName());
        }
    }
}
