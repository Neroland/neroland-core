package za.co.neroland.nerolandcore.energy;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A Nero storage inside another mod's transaction (Fabric's and NeoForge's transfer systems). Such a transaction may
 * still be undone, and a {@link NeroEnergyStorage} has no undo, so nothing touches the storage until the transaction is
 * final: until then the amounts only wait here and every question is answered as if they had already moved.
 *
 * <p>One transaction can reach a block through several sides, each with a handler of its own. What waits is therefore
 * counted for the whole block ({@code place}), or the same energy could be promised twice. Transactions never leave their
 * thread, so the count is per thread.</p>
 */
public final class PendingEnergy {

    private static final ThreadLocal<Map<Object, long[]>> WAITING = ThreadLocal.withInitial(HashMap::new);

    private final NeroEnergyStorage storage;
    private final Object place;
    private long in;
    private long out;

    /**
     * @param place what every handler of the same block has in common, such as its level and position; compared with
     *              {@code equals}. A storage shared by several blocks names itself with
     *              {@link NeroEnergyStorage#sharedBy()}.
     */
    public PendingEnergy(NeroEnergyStorage storage, Object place) {
        this.storage = storage;
        Object shared = storage.sharedBy();
        this.place = shared != null ? shared : Objects.requireNonNull(place);
    }

    /** What one handler has waiting, kept by the transaction so that it can go back to it. */
    public record Snapshot(long in, long out) {
    }

    public Snapshot snapshot() {
        return new Snapshot(this.in, this.out);
    }

    /** The transaction was undone back to {@code snapshot}. */
    public void restore(Snapshot snapshot) {
        change(snapshot.in() - this.in, snapshot.out() - this.out);
    }

    /** The transaction is final: move what waits. */
    public void commit() {
        long give = this.out;
        long take = this.in;
        change(-take, -give);
        if (give > 0) {
            this.storage.extract(give, false);
        }
        if (take > 0) {
            this.storage.insert(take, false);
        }
    }

    /** How much of {@code max} the storage would still take. Changes nothing; follow with {@link #insert}. */
    public long room(long max) {
        long waiting = waiting(0);
        return max <= 0 ? 0 : Math.max(0, this.storage.insert(add(waiting, max), true) - waiting);
    }

    /** How much of {@code max} the storage could still give. Changes nothing; follow with {@link #extract}. */
    public long available(long max) {
        long waiting = waiting(1);
        return max <= 0 ? 0 : Math.max(0, this.storage.extract(add(waiting, max), true) - waiting);
    }

    /** Let {@code amount}, as answered by {@link #room}, wait to go in. */
    public void insert(long amount) {
        change(amount, 0);
    }

    /** Let {@code amount}, as answered by {@link #available}, wait to come out. */
    public void extract(long amount) {
        change(0, amount);
    }

    public long amount() {
        return Math.max(0, add(this.storage.getAmount(), waiting(0)) - waiting(1));
    }

    public long capacity() {
        return this.storage.getCapacity();
    }

    private void change(long moreIn, long moreOut) {
        if (moreIn == 0 && moreOut == 0) {
            return;
        }
        this.in += moreIn;
        this.out += moreOut;
        Map<Object, long[]> all = WAITING.get();
        long[] sum = all.computeIfAbsent(this.place, key -> new long[2]);
        sum[0] += moreIn;
        sum[1] += moreOut;
        if (sum[0] == 0 && sum[1] == 0) {
            all.remove(this.place);
        }
    }

    private long waiting(int which) {
        long[] sum = WAITING.get().get(this.place);
        return sum == null ? 0 : sum[which];
    }

    private static long add(long a, long b) {
        long sum = a + b;
        return sum < 0 ? Long.MAX_VALUE : sum;
    }

    /** How many handlers' blocks have something waiting on this thread. For tests. */
    static int waitingPlaces() {
        return WAITING.get().size();
    }
}
