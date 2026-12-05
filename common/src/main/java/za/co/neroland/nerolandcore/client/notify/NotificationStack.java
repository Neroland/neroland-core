package za.co.neroland.nerolandcore.client.notify;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import org.jetbrains.annotations.Nullable;

/**
 * The timing and queueing behind Core's shared HUD notifications, with no Minecraft types so it is unit-tested.
 *
 * <p>Up to {@code maxVisible} cards are on screen at once, oldest at the top. Each slides in for
 * {@link #SLIDE_MS}, holds for its own duration (cut to {@link #QUEUED_HOLD_MS} while other cards wait) and slides
 * out for {@link #SLIDE_MS}; then the next waiting card takes its place. A card offered with a collapse key that
 * matches a card still waiting is folded into it ("+N more") instead of queuing again, and at most
 * {@link #MAX_WAITING} cards wait: anything past that is folded into the last waiting card. While
 * {@link #update} is told the HUD is paused (F1, F3) nothing ages.
 *
 * <p>Not thread safe: the renderer drives it on the render thread.
 *
 * @param <T> what a card shows
 */
public final class NotificationStack<T> {

    /** Slide in, and slide out. */
    public static final long SLIDE_MS = 250L;

    /** The longest a card holds while other cards wait, so a burst drains quickly. */
    public static final long QUEUED_HOLD_MS = 2_200L;

    /** Shortest and longest hold a card may ask for. */
    public static final long MIN_HOLD_MS = 1_000L;
    public static final long MAX_HOLD_MS = 15_000L;

    /** Most cards waiting behind the visible ones. */
    public static final int MAX_WAITING = 32;

    /** One card, waiting or on screen. */
    public static final class Slot<T> {
        private final T item;
        private final long holdMs;
        @Nullable
        private final String collapseKey;
        private int more;
        private long shownAt = Long.MIN_VALUE;
        /** The renderer's smoothed vertical position; {@link Float#NaN} until first laid out. */
        public float animY = Float.NaN;

        Slot(T item, long holdMs, @Nullable String collapseKey, int more) {
            this.item = item;
            this.holdMs = holdMs;
            this.collapseKey = collapseKey;
            this.more = Math.max(0, more);
        }

        public T item() {
            return this.item;
        }

        /** How many other notifications were folded into this card. */
        public int more() {
            return this.more;
        }

        /** Milliseconds since the card appeared (0 while waiting). */
        public long age(long now) {
            return this.shownAt == Long.MIN_VALUE ? 0L : Math.max(0L, now - this.shownAt);
        }

        boolean shown() {
            return this.shownAt != Long.MIN_VALUE;
        }
    }

    private final Deque<Slot<T>> waiting = new ArrayDeque<>();
    private final List<Slot<T>> visible = new ArrayList<>();
    private long lastUpdate = Long.MIN_VALUE;

    /** Clamps a requested on-screen time. */
    public static long clampHold(long holdMs) {
        return Math.max(MIN_HOLD_MS, Math.min(MAX_HOLD_MS, holdMs));
    }

    /**
     * Queues a card.
     *
     * @param item        what it shows
     * @param holdMs      time fully on screen (clamped to {@link #MIN_HOLD_MS}..{@link #MAX_HOLD_MS})
     * @param collapseKey cards with the same non-null key fold together while they wait
     * @param more        notifications this card already stands for besides itself
     */
    public void offer(T item, long holdMs, @Nullable String collapseKey, int more) {
        Objects.requireNonNull(item, "item");
        if (collapseKey != null) {
            for (Slot<T> slot : this.waiting) {
                if (collapseKey.equals(slot.collapseKey)) {
                    slot.more += 1 + Math.max(0, more);
                    return;
                }
            }
        }
        if (this.waiting.size() >= MAX_WAITING) {
            this.waiting.peekLast().more += 1 + Math.max(0, more);
            return;
        }
        this.waiting.addLast(new Slot<>(item, clampHold(holdMs), collapseKey, more));
    }

    /**
     * Advances the clock: retires finished cards and brings waiting ones on screen.
     *
     * @param now        a millisecond clock
     * @param paused     the HUD is hidden; cards keep their age
     * @param maxVisible how many cards may be on screen at once (at least one)
     */
    public void update(long now, boolean paused, int maxVisible) {
        long delta = this.lastUpdate == Long.MIN_VALUE ? 0L : Math.max(0L, now - this.lastUpdate);
        this.lastUpdate = now;
        if (paused) {
            for (Slot<T> slot : this.visible) {
                slot.shownAt += delta;
            }
            return;
        }
        boolean queued = !this.waiting.isEmpty();
        for (Iterator<Slot<T>> it = this.visible.iterator(); it.hasNext();) {
            Slot<T> slot = it.next();
            if (slot.age(now) >= total(slot, queued)) {
                it.remove();
            }
        }
        int cap = Math.max(1, maxVisible);
        while (this.visible.size() < cap && !this.waiting.isEmpty()) {
            Slot<T> next = this.waiting.pollFirst();
            next.shownAt = now;
            this.visible.add(next);
        }
    }

    /**
     * How far a card is on screen: 0 off to the side, 1 fully in. Rises over the slide in, falls over the slide out.
     */
    public float slide(Slot<T> slot, long now) {
        long age = slot.age(now);
        long hold = hold(slot, !this.waiting.isEmpty());
        if (age < SLIDE_MS) {
            return age / (float) SLIDE_MS;
        }
        long out = SLIDE_MS + hold;
        if (age > out) {
            return Math.max(0.0F, (SLIDE_MS + hold + SLIDE_MS - age) / (float) SLIDE_MS);
        }
        return 1.0F;
    }

    /** The cards on screen, top first. */
    public List<Slot<T>> visible() {
        return Collections.unmodifiableList(this.visible);
    }

    /** Cards waiting behind the visible ones. */
    public int waiting() {
        return this.waiting.size();
    }

    public boolean isEmpty() {
        return this.visible.isEmpty() && this.waiting.isEmpty();
    }

    /** Forgets every card (leaving a world, or notifications switched off). */
    public void clear() {
        this.visible.clear();
        this.waiting.clear();
        this.lastUpdate = Long.MIN_VALUE;
    }

    private static <T> long hold(Slot<T> slot, boolean queued) {
        return queued ? Math.min(slot.holdMs, QUEUED_HOLD_MS) : slot.holdMs;
    }

    private static <T> long total(Slot<T> slot, boolean queued) {
        return SLIDE_MS + hold(slot, queued) + SLIDE_MS;
    }
}
