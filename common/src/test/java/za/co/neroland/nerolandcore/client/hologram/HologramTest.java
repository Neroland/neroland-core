package za.co.neroland.nerolandcore.client.hologram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.client.mesh.QuadMesh;

class HologramTest {

    private static QuadMesh mesh() {
        return QuadMesh.builder(1).build();
    }

    @Test
    void aMeshIsBuiltAgainOnlyWhenItsVersionChanges() {
        HologramCache<String> cache = new HologramCache<>(4);
        QuadMesh first = cache.get("a", 1, HologramTest::mesh);
        assertSame(first, cache.get("a", 1, HologramTest::mesh));
        assertNotSame(first, cache.get("a", 2, HologramTest::mesh));
        assertEquals(1, cache.size());
    }

    @Test
    void theLeastRecentlyDrawnGoesFirst() {
        HologramCache<String> cache = new HologramCache<>(2);
        QuadMesh a = cache.get("a", 0, HologramTest::mesh);
        QuadMesh b = cache.get("b", 0, HologramTest::mesh);
        cache.get("a", 0, HologramTest::mesh);
        cache.get("c", 0, HologramTest::mesh);
        assertEquals(2, cache.size());
        assertSame(a, cache.get("a", 0, HologramTest::mesh));
        assertNotSame(b, cache.get("b", 0, HologramTest::mesh));
        cache.forget("b");
        cache.clear();
        assertEquals(0, cache.size());
    }

    @Test
    void theBandIsBrightestAtItsCentre() {
        HologramStyle style = new HologramStyle(-1, 1, 0.5F);
        assertEquals(1, style.brightness(1));
        assertTrue(style.brightness(1.25F) < 1 && style.brightness(1.25F) > HologramStyle.OUTSIDE_BAND);
        assertEquals(HologramStyle.OUTSIDE_BAND, style.brightness(2));
        assertEquals(1, HologramStyle.steady(-1).brightness(7));
    }

    @Test
    void theSweepStartsAndEndsOutsideTheMesh() {
        HologramStyle start = HologramStyle.sweeping(-1, 0, 2, 0, 80);
        assertEquals(HologramStyle.OUTSIDE_BAND, start.brightness(0), 1.0E-5F);
        HologramStyle end = HologramStyle.sweeping(-1, 0, 2, 79.999F, 80);
        assertEquals(HologramStyle.OUTSIDE_BAND, end.brightness(2), 1.0E-3F);
        assertEquals(1, HologramStyle.sweeping(-1, 0, 2, 120, 80).brightness(1), 1.0E-5F);
    }
}
