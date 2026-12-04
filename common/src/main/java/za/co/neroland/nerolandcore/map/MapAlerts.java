package za.co.neroland.nerolandcore.map;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

import za.co.neroland.nerolandcore.event.ListenerGuard;

/**
 * Located, transient alerts for one player (Core 1.27.0): a mod raises a {@link MapAlert} for a player and a
 * map consumer (NeroMaps) listening here pins it on that player's map until it is cleared or its time to live
 * runs out.
 *
 * <p><b>Nothing is stored and nothing is logged.</b> Core keeps no alert, no player id and no history: a
 * raise or a clear is handed to the listeners and forgotten. With no listener registered a raise is a no-op.
 * A listener that throws is skipped (reported once per class through {@code ListenerGuard}, without the
 * alert or the player), and the caller and the other listeners carry on.
 *
 * <p><b>Who gets an alert.</b> Raise only to the owner of the thing or a member of it (its access list), and
 * only about a thing; the position is the thing's, never a player's. Never raise to a nearest player. This
 * does not replace {@code LinkAlerts}, which stores app alerts; a mod that wants both raises both.
 *
 * <p>Call on the server thread; listeners only record state.
 */
public final class MapAlerts {

    /**
     * A clear request.
     *
     * @param moduleId the module that raised the alert
     * @param id       the alert's id
     */
    public record Cleared(String moduleId, String id) {

        public Cleared {
            if (moduleId == null || !MapCard.ID.matcher(moduleId).matches()) {
                throw new IllegalArgumentException("A map alert module id must match " + MapCard.ID_PATTERN);
            }
            if (id == null || !MapMarker.ID.matcher(id).matches()) {
                throw new IllegalArgumentException("A map alert id must match " + MapMarker.ID_PATTERN);
            }
        }
    }

    private static final List<BiConsumer<UUID, MapAlert>> RAISED = new CopyOnWriteArrayList<>();
    private static final List<BiConsumer<UUID, Cleared>> CLEARED = new CopyOnWriteArrayList<>();

    private MapAlerts() {
    }

    /** Raise {@code alert} for {@code player}: the owner or a member of the thing. */
    public static void raise(UUID player, MapAlert alert) {
        if (player == null || alert == null) {
            throw new IllegalArgumentException("A map alert needs a player and an alert");
        }
        dispatch("MapAlerts", RAISED, player, alert);
    }

    /** Clear {@code moduleId}'s alert {@code id} for {@code player}; a no-op when nobody shows it. */
    public static void clear(UUID player, String moduleId, String id) {
        if (player == null) {
            throw new IllegalArgumentException("Clearing a map alert needs a player");
        }
        Cleared cleared = new Cleared(moduleId, id);
        dispatch("MapAlerts.cleared", CLEARED, player, cleared);
    }

    /** Register a listener for raised alerts. */
    public static void onAlert(BiConsumer<UUID, MapAlert> listener) {
        if (listener != null) {
            RAISED.add(listener);
        }
    }

    /** Remove a raised-alert listener; {@code true} if it was registered. */
    public static boolean removeAlertListener(BiConsumer<UUID, MapAlert> listener) {
        return RAISED.remove(listener);
    }

    /** Register a listener for cleared alerts. */
    public static void onCleared(BiConsumer<UUID, Cleared> listener) {
        if (listener != null) {
            CLEARED.add(listener);
        }
    }

    /** Remove a cleared-alert listener; {@code true} if it was registered. */
    public static boolean removeClearedListener(BiConsumer<UUID, Cleared> listener) {
        return CLEARED.remove(listener);
    }

    private static <T> void dispatch(String bus, List<BiConsumer<UUID, T>> listeners, UUID player, T value) {
        if (listeners.isEmpty()) {
            return;
        }
        for (BiConsumer<UUID, T> listener : listeners) {
            try {
                listener.accept(player, value);
            } catch (RuntimeException failure) {
                ListenerGuard.report(bus, listener, failure);
            }
        }
    }
}
