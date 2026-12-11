package za.co.neroland.nerolandcore.stamina;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StaminaRulesTest {

    @Test
    void waitsForTheDelayThenRefillsPerTick() {
        assertEquals(50.0F, StaminaRules.regenerate(50.0F, 100.0F, 39, 40, 10.0F), 1.0E-6F);
        assertEquals(50.5F, StaminaRules.regenerate(50.0F, 100.0F, 40, 40, 10.0F), 1.0E-6F);
    }

    @Test
    void neverPassesTheMaximum() {
        assertEquals(100.0F, StaminaRules.regenerate(99.9F, 100.0F, 1_000, 40, 10.0F), 1.0E-6F);
        assertEquals(100.0F, StaminaRules.regenerate(250.0F, 100.0F, 0, 40, 10.0F), 1.0E-6F);
        assertEquals(0.0F, StaminaRules.regenerate(-5.0F, 100.0F, 0, 40, 10.0F), 1.0E-6F);
    }

    @Test
    void payingNeedsTheWholeCost() {
        assertTrue(StaminaRules.canPay(2.0F, 2.0F));
        assertFalse(StaminaRules.canPay(1.9F, 2.0F));
        assertTrue(StaminaRules.canPay(0.0F, 0.0F));
    }
}
