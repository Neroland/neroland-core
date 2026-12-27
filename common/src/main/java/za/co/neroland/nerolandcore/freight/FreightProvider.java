package za.co.neroland.nerolandcore.freight;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;

/**
 * A way to move goods between two places (Core 1.39.0): a train line, a cargo rocket, a ship. A mod registers one
 * with {@link Freight#register} at init.
 *
 * <p><b>Rules.</b>
 * <ul>
 *   <li>Every method runs on the server thread, and none may load or generate a chunk. An end whose chunk is not
 *       loaded still counts, so a provider keeps a saved record of its stations.</li>
 *   <li>Goods exist once. {@link #accept} takes all of them or none, and copies the stacks. From then on the
 *       provider holds them in its own saved data until {@link #collect} hands them out, exactly once. They are
 *       never dropped, never deleted and never put into a container unasked. {@link FreightHold} does this.</li>
 *   <li>A run that can't be finished ends in {@link FreightState#RETURNED}, not in a loss.</li>
 *   <li>Nothing here names a player, and a provider must not store one for a shipment.</li>
 *   <li>A provider uses only equipment inside the two places and only where its owner lets anyone use it, or it
 *       has no owner. Its own fuel or energy is paid as usual.</li>
 * </ul>
 *
 * <p>Run {@link FreightConformance} against your provider in a game test.
 */
public interface FreightProvider {

    /** A stable id in your own namespace, such as {@code nerologistics:train}. It is saved in tickets. */
    Identifier id();

    /** Lang key of a short name for the way of transport, such as "Freight Train". */
    String nameKey();

    /** What a run from one place to the other would be, or empty when this provider can't make it. */
    Optional<FreightQuote> quote(MinecraftServer server, FreightPlace from, FreightPlace to);

    /**
     * Takes a shipment. {@link Freight#ship} has already checked that the goods are whole, non-empty stacks and no
     * more than the quote's {@code maxStacks}.
     *
     * @return the shipment number, unique for this provider in this world, or empty to refuse; a refusal must
     *         leave no trace
     */
    OptionalLong accept(MinecraftServer server, FreightPlace from, FreightPlace to, List<ItemStack> goods);

    /** Where the shipment is; {@link FreightStatus#UNKNOWN} for a number this provider does not hold. */
    FreightStatus status(MinecraftServer server, long number);

    /**
     * Hands out the goods of a shipment that has {@linkplain FreightState#ARRIVED arrived} or
     * {@linkplain FreightState#RETURNED returned} and forgets it. An empty list otherwise, and on every later call.
     */
    List<ItemStack> collect(MinecraftServer server, long number);

    /**
     * Calls back a shipment that is still {@link FreightState#WAITING}, which makes it
     * {@link FreightState#RETURNED}.
     *
     * @return whether it was called back; false once it has left
     */
    boolean recall(MinecraftServer server, long number);
}
