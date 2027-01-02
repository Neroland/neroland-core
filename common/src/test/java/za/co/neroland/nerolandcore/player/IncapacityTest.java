package za.co.neroland.nerolandcore.player;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Who can't act. The player is null here: Core only hands it on. */
class IncapacityTest {

    @AfterEach
    void forget() {
        Incapacity.clear();
    }

    @Test
    void everybodyCanActUntilSomebodySaysOtherwise() {
        assertFalse(Incapacity.of(null));
        Incapacity.supply("test:awake", player -> false);
        assertFalse(Incapacity.of(null));
        Incapacity.supply("test:downed", player -> true);
        assertTrue(Incapacity.of(null));
    }

    @Test
    void aSourceReplacesItsOwnTest() {
        Incapacity.supply("test:downed", player -> true);
        Incapacity.supply("test:downed", player -> false);
        assertFalse(Incapacity.of(null));
    }

    @Test
    void aFailingSourceHoldsNobodyAndHidesNoOther() {
        Incapacity.supply("test:broken", player -> {
            throw new IllegalStateException("broken on purpose");
        });
        assertFalse(Incapacity.of(null));
        Incapacity.supply("test:downed", player -> true);
        assertTrue(Incapacity.of(null));
    }
}
