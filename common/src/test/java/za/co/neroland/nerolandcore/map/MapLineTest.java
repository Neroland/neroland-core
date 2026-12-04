package za.co.neroland.nerolandcore.map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static za.co.neroland.nerolandcore.map.MapTestSupport.MOON;
import static za.co.neroland.nerolandcore.map.MapTestSupport.OVERWORLD;
import static za.co.neroland.nerolandcore.map.MapTestSupport.id;

import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.map.MapLayerSink.Reject;

/** Line validation, the sink's line checks and budgets, and the old result constructor (Core 1.27.0). */
class MapLineTest {

    private static final Identifier A = id("fake", "a");
    private static final Identifier ICON = id("fake", "icon");
    private static final MapBounds NEAR = MapBounds.around(0, 0, 1000);

    private static MapLayerSink sink(int cap) {
        return MapLayerSink.create(List.of(MapLayerInfo.of(A, "map.a", ICON, MapScope.OWNER).withCap(cap)), OVERWORLD,
                NEAR);
    }

    private static MapLine line(String lineId, int points, int x0) {
        MapLine.Builder b = MapLine.builder(lineId, A, OVERWORLD);
        for (int i = 0; i < points; i++) {
            b.point(x0 + i, i % 2);
        }
        return b.build();
    }

    @Test
    void aLineIsValidatedCopiedAndReadable() {
        int[] xz = {0, 0, 10, 5, 20, -5};
        MapLine l = new MapLine("duct.1", A, OVERWORLD, xz, true, null, MapLabel.literal("Main"), 0xFF00FF00,
                null);
        xz[0] = 999;
        assertEquals(3, l.points());
        assertEquals(0, l.x(0));
        assertEquals(-5, l.z(2));
        assertEquals(MapFlow.IDLE, l.flow());
        assertEquals(new MapBounds(0, -5, 20, 5), l.bounds());
        assertNotSame(l.xz(), l.xz());
        assertArrayEquals(new int[] {0, 0, 10, 5, 20, -5}, l.xz());
        assertEquals(l, new MapLine("duct.1", A, OVERWORLD, new int[] {0, 0, 10, 5, 20, -5}, true, MapFlow.IDLE,
                MapLabel.literal("Main"), 0xFF00FF00, List.of()));
        assertThrows(IndexOutOfBoundsException.class, () -> l.x(3));
        assertFalse(l.toString().contains("Main"));
    }

    @Test
    void badLinesAreProgrammerErrors() {
        assertThrows(IllegalArgumentException.class, () -> line("one", 1, 0));
        assertThrows(IllegalArgumentException.class, () -> line("many", MapLine.MAX_POINTS + 1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new MapLine("odd", A, OVERWORLD, new int[] {0, 0, 1}, false, null, null, 0, null));
        assertThrows(IllegalArgumentException.class, () -> new MapLine("wide", A, OVERWORLD,
                new int[] {0, 0, MapBounds.MAX_SPAN + 10, 0}, false, null, null, 0, null));
        assertThrows(IllegalArgumentException.class, () -> line("Bad Id", 2, 0));
        assertThrows(IllegalArgumentException.class, () -> MapLine.builder("x", null, OVERWORLD).point(0, 0)
                .point(1, 1).build());
    }

    @Test
    void detailsFollowTheMarkerRule() {
        MapLine.Builder b = MapLine.builder("d", A, OVERWORLD).point(0, 0).point(1, 1);
        for (int i = 0; i < 6; i++) {
            b.detail(MapLabel.literal("d" + i));
        }
        b.detail(null);
        assertEquals(MapMarker.MAX_DETAILS, b.build().details().size());
    }

    @Test
    void theSinkChecksLinesLikeAreasAndSharesTheCapAndIdSpace() {
        MapLayerSink sink = sink(3);
        assertTrue(sink.line(line("l1", 2, 0)));
        assertTrue(sink.line(line("edge", 4, 999)), "a line crossing the bounds edge intersects them");
        assertFalse(sink.line(line("out", 2, 5000)));
        assertFalse(sink.line(MapLine.builder("moon", A, MOON).point(0, 0).point(1, 1).build()));
        assertFalse(sink.line(MapLine.builder("x", id("other", "a"), OVERWORLD).point(0, 0).point(1, 1).build()));
        assertFalse(sink.line(null));
        assertFalse(sink.marker(MapMarker.builder("l1", A, OVERWORLD, 0, 64, 0).build()), "ids are shared");
        assertTrue(sink.marker(MapMarker.builder("m", A, OVERWORLD, 0, 64, 0).build()));
        assertFalse(sink.line(line("l2", 2, 0)), "the cap is shared");
        sink.seal();
        assertFalse(sink.line(line("late", 2, 0)));
        MapQueryResult r = sink.result(0);
        assertEquals(2, r.lines().size());
        assertEquals(1, r.markers().size());
        assertEquals(1, r.rejected(Reject.OUT_OF_BOUNDS));
        assertEquals(1, r.rejected(Reject.WRONG_DIMENSION));
        assertEquals(2, r.rejected(Reject.UNKNOWN_LAYER));
        assertEquals(1, r.rejected(Reject.DUPLICATE_ID));
        assertEquals(1, r.rejected(Reject.CAP));
        assertEquals(Set.of(A), r.truncatedLayers());
    }

    @Test
    void thePointBudgetHoldsPerLayer() {
        MapLayerSink sink = sink(MapLayerInfo.HARD_CAP);
        int accepted = 0;
        for (int i = 0; i < 50; i++) {
            if (sink.line(line("l" + i, MapLine.MAX_POINTS, 0))) {
                accepted++;
            }
        }
        assertEquals(MapLayerSink.MAX_LINE_POINTS_PER_LAYER / MapLine.MAX_POINTS, accepted);
        assertTrue(sink.result(0).truncatedLayers().contains(A));
    }

    @Test
    void theOldResultConstructorStillWorksAndHasNoLines() {
        MapMarker m = MapMarker.builder("m", A, OVERWORLD, 0, 64, 0).build();
        MapQueryResult r = new MapQueryResult(List.of(m), List.of(), Set.of(), Map.of(), false, 5L);
        assertEquals(List.of(m), r.markers());
        assertTrue(r.lines().isEmpty());
        assertEquals(5L, r.elapsedNanos());
        assertTrue(MapQueryResult.empty().lines().isEmpty());
    }
}
