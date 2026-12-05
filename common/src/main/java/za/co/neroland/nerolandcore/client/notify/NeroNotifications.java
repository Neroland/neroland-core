package za.co.neroland.nerolandcore.client.notify;

import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.IntSupplier;

import net.minecraft.resources.Identifier;

import za.co.neroland.nerolandcore.config.CoreConfig;

/**
 * Core's shared HUD notification stack: every Nero mod posts its on-screen notifications here, so they stack in
 * one corner (top left by default) and never draw over each other.
 *
 * <pre>{@code
 * NeroNotifications.post(HudNotification.builder("mymod")
 *         .title(Component.translatable("hud.mymod.unlocked"))
 *         .body(Component.translatable(thing.titleKey()))
 *         .icon(new ItemStack(Items.BOOK))
 *         .collapseKey("unlocked")
 *         .build());
 * }</pre>
 *
 * <p>A mod with a steady panel in a corner (a needs list, a companion strip) calls {@link #reserve} once, so the
 * cards stack below the panel instead of over it.
 *
 * <p>Client only: call it from client code. {@link #post} may be called from any thread; the cards are taken in
 * on the render thread. The player can switch the stack off, cap the cards shown and pick the corner in
 * {@code config/nerolandcore.properties}. Nothing is stored, logged or sent.
 *
 * @since 1.28.0
 */
public final class NeroNotifications {

    /** A screen corner. */
    public enum Corner {
        TOP_LEFT,
        TOP_RIGHT;

        /** Parses a config value; anything unknown is {@link #TOP_LEFT}. */
        public static Corner parse(String text) {
            return text != null && "TOP_RIGHT".equalsIgnoreCase(text.trim()) ? TOP_RIGHT : TOP_LEFT;
        }
    }

    record Reservation(Corner corner, IntSupplier height) {
    }

    private static final Queue<HudNotification> INBOX = new ConcurrentLinkedQueue<>();
    private static final Map<Identifier, Reservation> RESERVATIONS = new ConcurrentHashMap<>();

    private NeroNotifications() {
    }

    /** Queues a card. Dropped when the player switched notifications off. */
    public static void post(HudNotification notification) {
        Objects.requireNonNull(notification, "notification");
        if (!enabled()) {
            return;
        }
        INBOX.add(notification);
    }

    /** Whether the player wants notifications at all (client config {@code hudNotificationsEnabled}). */
    public static boolean enabled() {
        return CoreConfig.HUD_NOTIFICATIONS_ENABLED.get();
    }

    /** The corner the stack sits in (client config {@code hudNotificationsCorner}). */
    public static Corner corner() {
        return Corner.parse(CoreConfig.HUD_NOTIFICATIONS_CORNER.get());
    }

    /**
     * Keeps room for a steady panel in a corner. {@code height} is asked every frame on the render thread and
     * returns the panel's current height in GUI pixels from the top of the screen (0 while it is hidden). Calling
     * again with the same id replaces the reservation.
     */
    public static void reserve(Identifier id, Corner corner, IntSupplier height) {
        RESERVATIONS.put(Objects.requireNonNull(id, "id"),
                new Reservation(Objects.requireNonNull(corner, "corner"), Objects.requireNonNull(height, "height")));
    }

    /** Drops a reservation. */
    public static void release(Identifier id) {
        RESERVATIONS.remove(id);
    }

    /** The lowest reserved edge in {@code corner}; a throwing supplier counts as 0. */
    static int reservedHeight(Corner corner) {
        int max = 0;
        for (Reservation reservation : RESERVATIONS.values()) {
            if (reservation.corner() != corner) {
                continue;
            }
            try {
                max = Math.max(max, reservation.height().getAsInt());
            } catch (RuntimeException ignored) {
                // A broken panel must not take the notifications down with it.
            }
        }
        return max;
    }

    /** Render thread: the next posted card, or null. */
    static HudNotification poll() {
        return INBOX.poll();
    }

    /** Drops every posted card not yet taken in. */
    static void drain() {
        INBOX.clear();
    }
}
