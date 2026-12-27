package za.co.neroland.nerolandcore.freight;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

/**
 * Checks a {@link FreightProvider} against the contract (Core 1.39.0). It lives in the main source set because other
 * mods depend on Core's jar, and it throws {@link AssertionError}. Run it from a game test, or from a plain JVM test
 * with a null server when the provider needs none:
 *
 * <pre>{@code
 * new FreightConformance(provider, server, from, to, nowhere, () -> List.of(new ItemStack(Items.BREAD, 12)))
 *         .verify(number -> hold.arrive(number));
 * }</pre>
 *
 * <p>It ships through the provider and collects everything it shipped, so nothing is left behind when it passes.
 */
public final class FreightConformance {

    private final FreightProvider provider;
    private final MinecraftServer server;
    private final FreightPlace from;
    private final FreightPlace to;
    private final FreightPlace nowhere;
    private final Supplier<List<ItemStack>> goods;

    /**
     * @param from    a place the provider serves
     * @param to      another place it can reach from there
     * @param nowhere a place without any of its equipment
     * @param goods   fresh whole stacks on every call, at most what one shipment holds
     */
    public FreightConformance(FreightProvider provider, MinecraftServer server, FreightPlace from, FreightPlace to,
            FreightPlace nowhere, Supplier<List<ItemStack>> goods) {
        this.provider = provider;
        this.server = server;
        this.from = from;
        this.to = to;
        this.nowhere = nowhere;
        this.goods = goods;
    }

    /** Brings one shipment to its destination, whatever that takes. */
    @FunctionalInterface
    public interface Carrier {
        void carry(long number);
    }

    /** Runs every check. */
    public void verify(Carrier carrier) {
        check(!"minecraft".equals(this.provider.id().getNamespace()), "the id must be in the mod's own namespace");
        check(this.provider.nameKey() != null && !this.provider.nameKey().isBlank(), "nameKey is empty");
        verifyQuotes();
        verifyRefusals();
        verifyDelivery(carrier);
        verifyRecall(carrier);
    }

    private void verifyQuotes() {
        Optional<FreightQuote> quote = quote(this.from, this.to);
        check(quote.isPresent(), "no quote between two places it serves");
        check(quote.get().provider().equals(this.provider.id()), "the quote names another provider");
        check(quote(this.from, this.nowhere).isEmpty(), "a quote to a place it does not serve");
        check(quote(this.nowhere, this.to).isEmpty(), "a quote from a place it does not serve");
        check(quote(this.from, this.from).isEmpty(), "a quote from a place to itself");
    }

    private void verifyRefusals() {
        check(this.provider.accept(this.server, this.from, this.nowhere, this.goods.get()).isEmpty(),
                "accepted goods for a place it does not serve");
        check(this.provider.accept(this.server, this.from, this.to, List.of()).isEmpty(),
                "accepted an empty shipment");
        check(this.provider.status(this.server, -7L).state() == FreightState.UNKNOWN,
                "knows a shipment it never took");
        check(this.provider.collect(this.server, -7L).isEmpty(), "handed out goods it never took");
        check(!this.provider.recall(this.server, -7L), "recalled a shipment it never took");
    }

    private void verifyDelivery(Carrier carrier) {
        List<ItemStack> sent = new ArrayList<>(this.goods.get());
        long first = accept(sent);
        long second = accept(this.goods.get());
        check(first != second, "two shipments share a number");
        // The sender's own stacks are its business again: changing them must not reach the goods in care.
        sent.forEach(stack -> stack.setCount(0));
        sent.clear();

        FreightState before = state(first);
        check(before == FreightState.WAITING || before == FreightState.MOVING, "a new shipment is " + before);
        check(this.provider.collect(this.server, first).isEmpty(), "handed out goods before they arrived");
        for (long number : new long[] {first, second}) {
            carrier.carry(number);
            check(state(number) == FreightState.ARRIVED, "a carried shipment is " + state(number));
            check(!this.provider.recall(this.server, number), "recalled a shipment that had arrived");
            same(this.provider.collect(this.server, number));
            check(this.provider.collect(this.server, number).isEmpty(), "handed out the same goods twice");
            check(state(number) == FreightState.UNKNOWN, "still knows a collected shipment");
        }
    }

    /** Only for a provider whose shipments wait first; one that leaves at once has nothing to recall. */
    private void verifyRecall(Carrier carrier) {
        long number = accept(this.goods.get());
        boolean waiting = state(number) == FreightState.WAITING;
        boolean recalled = this.provider.recall(this.server, number);
        check(recalled == waiting, waiting ? "a waiting shipment can't be recalled" : "recalled a moving shipment");
        if (recalled) {
            check(state(number) == FreightState.RETURNED, "a recalled shipment is " + state(number));
            same(this.provider.collect(this.server, number));
            check(this.provider.collect(this.server, number).isEmpty(), "handed out returned goods twice");
        } else {
            carrier.carry(number);
            same(this.provider.collect(this.server, number));
        }
    }

    private Optional<FreightQuote> quote(FreightPlace start, FreightPlace end) {
        return this.provider.quote(this.server, start, end);
    }

    private long accept(List<ItemStack> stacks) {
        return this.provider.accept(this.server, this.from, this.to, stacks)
                .orElseThrow(() -> failure("refused goods it had quoted for"));
    }

    private FreightState state(long number) {
        return this.provider.status(this.server, number).state();
    }

    private void same(List<ItemStack> got) {
        List<ItemStack> want = this.goods.get();
        boolean same = got.size() == want.size();
        for (int i = 0; same && i < want.size(); i++) {
            same = ItemStack.matches(want.get(i), got.get(i));
        }
        check(same, "the goods that came out are not the goods that went in");
    }

    private void check(boolean ok, String problem) {
        if (!ok) {
            throw failure(problem);
        }
    }

    private AssertionError failure(String problem) {
        return new AssertionError("Freight provider " + this.provider.id() + ": " + problem);
    }
}
