package za.co.neroland.nerolandcore.freight;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * The goods a {@link FreightProvider} has in its care (Core 1.39.0). A provider keeps one inside its own
 * {@code SavedData} and lets it do the bookkeeping, so that no shipment is lost or handed out twice.
 *
 * <pre>
 * accept ──► WAITING ──depart──► MOVING ──arrive / tick──► ARRIVED ──collect──► (forgotten)
 *               └────recall / turnBack────┴──────────────► RETURNED ──collect──► (forgotten)
 * </pre>
 *
 * <p>Every change calls the listener, which should be {@code setDirty}. Core never saves this itself. A shipment
 * holds goods, places, times and the provider's own {@code carrier} note; never put a player in the note.
 */
public final class FreightHold {

    /** The most shipments one hold keeps; it refuses more. */
    public static final int MAX_SHIPMENTS = 1024;

    public static final Codec<FreightHold> CODEC = RecordCodecBuilder.create(in -> in.group(
            Codec.LONG.fieldOf("next").forGetter(hold -> hold.next),
            Shipment.CODEC.listOf().fieldOf("shipments").forGetter(FreightHold::shipments)
    ).apply(in, FreightHold::new));

    private final Map<Long, Shipment> shipments = new LinkedHashMap<>();
    private long next;
    private Runnable listener = () -> { };

    public FreightHold() {
        this(1L, List.of());
    }

    private FreightHold(long next, List<Shipment> saved) {
        this.next = Math.max(1L, next);
        for (Shipment shipment : saved) {
            this.shipments.put(shipment.number(), shipment);
            this.next = Math.max(this.next, shipment.number() + 1);
        }
    }

    /** Sets what to call after every change. */
    public void onChange(Runnable changed) {
        this.listener = changed;
    }

    /**
     * Takes goods in as {@link FreightState#WAITING}.
     *
     * @param carrier a note of the provider's own, such as a line name or a pad position; may be empty
     * @return the shipment number, or empty when the goods are not whole stacks or the hold is full
     */
    public OptionalLong accept(FreightPlace from, FreightPlace to, List<ItemStack> goods, String carrier) {
        if (!Freight.wholeStacks(goods) || this.shipments.size() >= MAX_SHIPMENTS) {
            return OptionalLong.empty();
        }
        long number = this.next++;
        put(new Shipment(number, from, to, Freight.copyOf(goods), FreightState.WAITING, FreightStatus.NO_TIME,
                FreightStatus.NO_TIME, carrier));
        return OptionalLong.of(number);
    }

    /**
     * A waiting shipment leaves.
     *
     * @param arrives when {@link #tick} should mark it arrived, or {@link FreightStatus#NO_TIME} to wait for
     *                {@link #arrive}
     */
    public boolean depart(long number, long now, long arrives, String carrier) {
        Shipment shipment = this.shipments.get(number);
        if (shipment == null || shipment.state() != FreightState.WAITING) {
            return false;
        }
        put(new Shipment(number, shipment.from(), shipment.to(), shipment.goods(), FreightState.MOVING, now, arrives,
                carrier));
        return true;
    }

    /** Moves the arrival of a shipment under way, for example while its track is broken. */
    public boolean delay(long number, long arrives) {
        Shipment shipment = this.shipments.get(number);
        if (shipment == null || shipment.state() != FreightState.MOVING) {
            return false;
        }
        put(new Shipment(number, shipment.from(), shipment.to(), shipment.goods(), FreightState.MOVING,
                shipment.departed(), arrives, shipment.carrier()));
        return true;
    }

    /** A shipment under way is at its destination and waits there to be collected. */
    public boolean arrive(long number) {
        return settle(number, FreightState.ARRIVED, false);
    }

    /** A waiting shipment is called back. */
    public boolean recall(long number) {
        return settle(number, FreightState.RETURNED, true);
    }

    /** A shipment can't be delivered and goes back, whether it had left or not. */
    public boolean turnBack(long number) {
        return settle(number, FreightState.RETURNED, false) || recall(number);
    }

    /** Marks every shipment arrived whose time has come. Returns how many. */
    public int tick(long now) {
        int arrived = 0;
        for (Shipment shipment : shipments()) {
            if (shipment.state() == FreightState.MOVING && shipment.arrives() != FreightStatus.NO_TIME
                    && shipment.arrives() <= now && arrive(shipment.number())) {
                arrived++;
            }
        }
        return arrived;
    }

    /** Hands out the goods of an arrived or returned shipment and forgets it; empty otherwise. */
    public List<ItemStack> collect(long number) {
        Shipment shipment = this.shipments.get(number);
        if (shipment == null || !shipment.state().collectable()) {
            return List.of();
        }
        this.shipments.remove(number);
        this.listener.run();
        return new ArrayList<>(shipment.goods());
    }

    public FreightStatus status(long number) {
        Shipment shipment = this.shipments.get(number);
        return shipment == null ? FreightStatus.UNKNOWN
                : new FreightStatus(shipment.state(), shipment.departed(), shipment.arrives());
    }

    /** One shipment, or null. Do not change its stacks. */
    public @Nullable Shipment get(long number) {
        return this.shipments.get(number);
    }

    /** Every shipment, oldest first. Do not change their stacks. */
    public List<Shipment> shipments() {
        return List.copyOf(this.shipments.values());
    }

    public boolean isEmpty() {
        return this.shipments.isEmpty();
    }

    private boolean settle(long number, FreightState state, boolean fromWaiting) {
        Shipment shipment = this.shipments.get(number);
        if (shipment == null
                || shipment.state() != (fromWaiting ? FreightState.WAITING : FreightState.MOVING)) {
            return false;
        }
        put(new Shipment(number, shipment.from(), shipment.to(), shipment.goods(), state, shipment.departed(),
                shipment.arrives(), shipment.carrier()));
        return true;
    }

    private void put(Shipment shipment) {
        this.shipments.put(shipment.number(), shipment);
        this.listener.run();
    }

    /** One shipment in care. */
    public record Shipment(long number, FreightPlace from, FreightPlace to, List<ItemStack> goods, FreightState state,
            long departed, long arrives, String carrier) {

        static final Codec<Shipment> CODEC = RecordCodecBuilder.create(in -> in.group(
                Codec.LONG.fieldOf("number").forGetter(Shipment::number),
                FreightPlace.CODEC.fieldOf("from").forGetter(Shipment::from),
                FreightPlace.CODEC.fieldOf("to").forGetter(Shipment::to),
                ItemStack.CODEC.listOf().fieldOf("goods").forGetter(Shipment::goods),
                FreightState.CODEC.fieldOf("state").forGetter(Shipment::state),
                Codec.LONG.fieldOf("departed").forGetter(Shipment::departed),
                Codec.LONG.fieldOf("arrives").forGetter(Shipment::arrives),
                Codec.STRING.optionalFieldOf("carrier", "").forGetter(Shipment::carrier)
        ).apply(in, Shipment::new));
    }
}
