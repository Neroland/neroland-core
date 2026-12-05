package za.co.neroland.nerolandcore.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static za.co.neroland.nerolandcore.map.MapTestSupport.OVERWORLD;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

import net.minecraft.core.BlockPos;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.link.LinkAlert;

/** Located alerts: validation, dispatch, listener isolation and the no-listener no-op (Core 1.27.0). */
class MapAlertsTest {

    private static MapAlert alert(int ttl) {
        return MapAlert.of("duct.7.stalled", "fake", LinkAlert.Severity.WARN, OVERWORLD, new BlockPos(1, 64, 2), ttl);
    }

    @Test
    void alertsAreValidatedAndTheirLifetimeClamped() {
        assertEquals(MapAlert.MIN_TTL, alert(0).ttlSeconds());
        assertEquals(MapAlert.MAX_TTL, alert(99_999).ttlSeconds());
        assertEquals(30, alert(30).ttlSeconds());
        assertThrows(IllegalArgumentException.class, () -> MapAlert.of("Bad Id", "fake", LinkAlert.Severity.INFO,
                OVERWORLD, new BlockPos(0, 64, 0), 30));
        assertThrows(IllegalArgumentException.class, () -> MapAlert.of("ok", "Bad Mod", LinkAlert.Severity.INFO,
                OVERWORLD, new BlockPos(0, 64, 0), 30));
        assertThrows(IllegalArgumentException.class, () -> MapAlert.of("ok", "fake", null, OVERWORLD,
                new BlockPos(0, 64, 0), 30));
        assertThrows(IllegalArgumentException.class, () -> MapAlert.of("ok", "fake", LinkAlert.Severity.INFO, null,
                new BlockPos(0, 64, 0), 30));
    }

    @Test
    void raiseAndClearReachListenersAndAThrowingListenerIsSkipped() {
        UUID player = UUID.randomUUID();
        List<MapAlert> raised = new ArrayList<>();
        List<MapAlerts.Cleared> cleared = new ArrayList<>();
        BiConsumer<UUID, MapAlert> bad = (p, a) -> {
            throw new IllegalStateException("listener bug");
        };
        BiConsumer<UUID, MapAlert> good = (p, a) -> {
            if (p.equals(player)) {
                raised.add(a);
            }
        };
        BiConsumer<UUID, MapAlerts.Cleared> badClear = (p, c) -> {
            throw new IllegalStateException("listener bug");
        };
        BiConsumer<UUID, MapAlerts.Cleared> goodClear = (p, c) -> {
            if (p.equals(player)) {
                cleared.add(c);
            }
        };
        MapAlerts.onAlert(bad);
        MapAlerts.onAlert(good);
        MapAlerts.onCleared(badClear);
        MapAlerts.onCleared(goodClear);
        try {
            MapAlerts.raise(player, alert(30));
            MapAlerts.clear(player, "fake", "duct.7.stalled");
            assertEquals(List.of(alert(30)), raised);
            assertEquals(List.of(new MapAlerts.Cleared("fake", "duct.7.stalled")), cleared);
        } finally {
            assertTrue(MapAlerts.removeAlertListener(bad));
            assertTrue(MapAlerts.removeAlertListener(good));
            assertTrue(MapAlerts.removeClearedListener(badClear));
            assertTrue(MapAlerts.removeClearedListener(goodClear));
        }
        MapAlerts.raise(player, alert(30));
        assertEquals(1, raised.size(), "with no listener a raise does nothing");
        assertFalse(MapAlerts.removeAlertListener(good));
    }

    @Test
    void malformedCallsAreRejected() {
        UUID player = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> MapAlerts.raise(null, alert(30)));
        assertThrows(IllegalArgumentException.class, () -> MapAlerts.raise(player, null));
        assertThrows(IllegalArgumentException.class, () -> MapAlerts.clear(null, "fake", "x"));
        assertThrows(IllegalArgumentException.class, () -> MapAlerts.clear(player, "fake", "Bad Id"));
        assertThrows(IllegalArgumentException.class, () -> MapAlerts.clear(player, null, "x"));
    }
}
