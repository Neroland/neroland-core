package za.co.neroland.nerolandcore.radiation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class RadiationTest {

    @AfterEach
    void reset() {
        Radiation.clearForTest();
    }

    @Test
    void everywhereIsCleanWithoutAProvider() {
        assertFalse(Radiation.active());
        assertEquals(0, Radiation.levelAt(null, null));
        assertFalse(Radiation.harmful(null, null));
    }

    @Test
    void theHighestReadingCounts() {
        Radiation.register((level, pos) -> 30);
        Radiation.register((level, pos) -> 45);
        assertTrue(Radiation.active());
        assertEquals(45, Radiation.levelAt(null, null));
        assertFalse(Radiation.harmful(null, null));
        Radiation.register((level, pos) -> Radiation.HARMFUL_LEVEL);
        assertTrue(Radiation.harmful(null, null));
    }

    @Test
    void readingsStayOnTheScale() {
        Radiation.register((level, pos) -> -5);
        assertEquals(0, Radiation.levelAt(null, null));
        Radiation.register((level, pos) -> 5000);
        assertEquals(Radiation.MAX_LEVEL, Radiation.levelAt(null, null));
    }

    @Test
    void aBrokenProviderIsSkipped() {
        Radiation.register((level, pos) -> {
            throw new IllegalStateException("broken");
        });
        Radiation.register((level, pos) -> 20);
        assertEquals(20, Radiation.levelAt(null, null));
        assertEquals(20, Radiation.levelAt(null, null));
    }
}
