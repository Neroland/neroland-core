package za.co.neroland.nerolandcore.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static za.co.neroland.nerolandcore.map.MapTestSupport.MOON;
import static za.co.neroland.nerolandcore.map.MapTestSupport.OVERWORLD;
import static za.co.neroland.nerolandcore.map.MapTestSupport.id;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.map.MapTestSupport.FakeProvider;

/** Ranges and the system chart: value rules and the registry's guards (Core 1.27.0). */
class MapRangeAndSystemTest {

    private static final Identifier ICON = id("fake", "icon");
    private static final MapViewer VIEWER = MapTestSupport.online(UUID.randomUUID(), OVERWORLD, 0, 0);
    private static final MapViewer OFFLINE = MapViewer.forTest(UUID.randomUUID(), null, null, null);

    @AfterEach
    void clear() {
        MapLayerRegistry.clearForTest();
    }

    private static FakeProvider provider() {
        return new FakeProvider("fake", List.of(), (v, d, b, s) -> { });
    }

    private static MapRange range(String ns, String path, int reach) {
        return MapRange.of(id(ns, path), OVERWORLD, reach, reach / 2, ICON);
    }

    private static MapBody body(String ns, String path, MapBody.Kind kind) {
        return new MapBody(id(ns, path), null, null, 0, 1, kind, ICON, null, false);
    }

    @Test
    void rangeValuesAreClamped() {
        MapRange r = new MapRange(id("fake", "o2"), OVERWORLD, 99_999, 99_999, ICON, null, 0, null);
        assertEquals(MapRange.MAX_REACH, r.reachBlocks());
        assertEquals(MapRange.MAX_REACH, r.warnBlocks());
        assertEquals(0, MapRange.of(id("fake", "o2"), OVERWORLD, -5, 10, ICON).warnBlocks());
        List<MapRange.SafePoint> many = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            many.add(new MapRange.SafePoint(i, i));
        }
        many.add(null);
        assertEquals(MapRange.MAX_SAFE_POINTS, r.withSafePoints(many).safePoints().size());
        assertThrows(IllegalArgumentException.class, () -> MapRange.of(null, OVERWORLD, 1, 1, ICON));
        assertThrows(IllegalArgumentException.class, () -> MapRange.of(id("fake", "o2"), null, 1, 1, ICON));
    }

    @Test
    void rangesAreGuardedFilteredAndCapped() {
        FakeProvider p = provider();
        AtomicInteger calls = new AtomicInteger();
        p.rangesFn = v -> {
            calls.incrementAndGet();
            List<MapRange> out = new ArrayList<>();
            out.add(range("other", "spoof", 100));
            out.add(MapRange.of(id("fake", "moon"), MOON, 100, 10, ICON));
            out.add(null);
            for (int i = 0; i < 6; i++) {
                out.add(range("fake", "r" + (i % 5), 100));
            }
            return out;
        };
        MapLayerRegistry.register(p);
        List<MapRange> ranges = MapLayerRegistry.ranges("fake", VIEWER);
        assertEquals(MapRange.MAX_PER_PROVIDER, ranges.size());
        assertTrue(ranges.stream().allMatch(r -> r.modId().equals("fake") && r.dimension().equals(OVERWORLD)));
        assertTrue(MapLayerRegistry.ranges("fake", OFFLINE).isEmpty());
        assertEquals(1, calls.get(), "an offline viewer never reaches the provider");
        assertTrue(MapLayerRegistry.ranges("nobody", VIEWER).isEmpty());
        assertTrue(MapLayerRegistry.ranges("fake", null).isEmpty());
        p.rangesFn = v -> {
            throw new IllegalStateException("range bug");
        };
        assertTrue(MapLayerRegistry.ranges("fake", VIEWER).isEmpty());
        p.rangesFn = v -> null;
        assertTrue(MapLayerRegistry.ranges("fake", VIEWER).isEmpty());
    }

    @Test
    void bodiesAndLinksAreValidated() {
        assertEquals(MapBody.MAX_ORBIT, new MapBody(id("fake", "p"), OVERWORLD, null, 500, 1, MapBody.Kind.PLANET,
                ICON, null, true).orbit());
        assertEquals(1, new MapBody(id("fake", "p"), null, null, 0, -3, MapBody.Kind.STAR, ICON, null, false).size());
        assertEquals(MapBody.MAX_SIZE,
                new MapBody(id("fake", "p"), null, null, 0, 99, MapBody.Kind.STAR, ICON, null, false).size());
        assertThrows(IllegalArgumentException.class, () -> new MapBody(id("fake", "p"), null, id("fake", "p"), 0, 1,
                MapBody.Kind.MOON, ICON, null, false));
        assertThrows(IllegalArgumentException.class,
                () -> new MapBody(id("fake", "p"), null, null, 0, 1, null, ICON, null, false));
        assertThrows(IllegalArgumentException.class, () -> MapBodyLink.of("l", id("fake", "a"), id("fake", "a")));
        assertThrows(IllegalArgumentException.class, () -> MapBodyLink.of("Bad Id", id("fake", "a"), id("fake", "b")));
        assertEquals(MapFlow.IDLE,
                new MapBodyLink("l", id("fake", "a"), id("other", "b"), null, true, null, 0).flow());
    }

    @Test
    void aSystemIsTrimmedAndDeduplicated() {
        List<MapBody> bodies = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            bodies.add(body("fake", "b" + i, MapBody.Kind.PLANET));
        }
        bodies.add(0, body("fake", "b1", MapBody.Kind.MOON));
        bodies.add(null);
        List<MapBodyLink> links = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            links.add(MapBodyLink.of("l" + i, id("fake", "b0"), id("fake", "b1")));
        }
        MapSystem system = new MapSystem(bodies, links);
        assertEquals(MapSystem.MAX_BODIES, system.bodies().size());
        assertEquals(MapBody.Kind.MOON, system.bodies().get(0).kind(), "a repeated id keeps its first entry");
        assertEquals(MapSystem.MAX_LINKS, system.links().size());
        assertThrows(UnsupportedOperationException.class, () -> system.bodies().clear());
        assertTrue(MapSystem.empty().isEmpty());
        assertTrue(new MapSystem(null, null).isEmpty());
    }

    @Test
    void theSystemIsGuardedAndKeepsOnlyTheProvidersBodies() {
        FakeProvider p = provider();
        p.systemFn = v -> new MapSystem(List.of(body("fake", "home", MapBody.Kind.PLANET),
                body("other", "spoof", MapBody.Kind.STATION)),
                List.of(MapBodyLink.of("route", id("fake", "home"), id("other", "sun"))));
        MapLayerRegistry.register(p);
        MapSystem s = MapLayerRegistry.system("fake", VIEWER);
        assertEquals(List.of(id("fake", "home")), s.bodies().stream().map(MapBody::id).toList());
        assertEquals(1, s.links().size(), "a link may end at another mod's body");
        assertTrue(MapLayerRegistry.system("fake", OFFLINE).bodies().size() == 1);
        p.systemFn = v -> {
            throw new IllegalStateException("system bug");
        };
        assertSame(MapSystem.empty(), MapLayerRegistry.system("fake", VIEWER));
        p.systemFn = v -> null;
        assertSame(MapSystem.empty(), MapLayerRegistry.system("fake", VIEWER));
        assertSame(MapSystem.empty(), MapLayerRegistry.system("nobody", VIEWER));
        assertSame(MapSystem.empty(), MapLayerRegistry.system("fake", null));
    }
}
