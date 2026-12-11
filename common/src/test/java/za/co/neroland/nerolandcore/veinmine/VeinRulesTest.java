package za.co.neroland.nerolandcore.veinmine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VeinRulesTest {

    @Test
    void xpCurveMatchesTheDocumentedTotals() {
        assertEquals(0L, VeinRules.xpToReach(1, 20));
        assertEquals(20L, VeinRules.xpToReach(2, 20));
        assertEquals(60L, VeinRules.xpToReach(3, 20));
        assertEquals(8_700L, VeinRules.xpToReach(30, 20));
    }

    @Test
    void levelFollowsXpAndStopsAtTheCap() {
        assertEquals(1, VeinRules.levelFor(0L, 20, 30));
        assertEquals(1, VeinRules.levelFor(19L, 20, 30));
        assertEquals(2, VeinRules.levelFor(20L, 20, 30));
        assertEquals(30, VeinRules.levelFor(8_700L, 20, 30));
        assertEquals(30, VeinRules.levelFor(Long.MAX_VALUE / 4, 20, 30));
    }

    @Test
    void veinSizeGrowsEvenlyFromFirstToMaxLevel() {
        assertEquals(6, VeinRules.maxBlocks(1, 30, 6, 64));
        assertEquals(64, VeinRules.maxBlocks(30, 30, 6, 64));
        int previous = 0;
        for (int level = 1; level <= 30; level++) {
            int blocks = VeinRules.maxBlocks(level, 30, 6, 64);
            assertTrue(blocks >= previous, "vein size never shrinks with level");
            previous = blocks;
        }
        assertEquals(64, VeinRules.maxBlocks(99, 30, 6, 64), "levels above the cap count as the cap");
    }

    @Test
    void speedAndCostImproveWithLevel() {
        assertEquals(4, VeinRules.ticksPerBlock(1, 30, 4, 2));
        assertEquals(2, VeinRules.ticksPerBlock(30, 30, 4, 2));
        assertEquals(2.0F, VeinRules.staminaCost(1, 30, 2.0D, 1.25D), 1.0E-6F);
        assertEquals(1.25F, VeinRules.staminaCost(30, 30, 2.0D, 1.25D), 1.0E-6F);
        assertEquals(1, VeinRules.ticksPerBlock(1, 1, 0, 0), "never faster than one block a tick");
    }

    @Test
    void aSingleLevelConfigUsesTheMaxValues() {
        assertEquals(64, VeinRules.maxBlocks(1, 1, 6, 64));
        assertEquals(1, VeinRules.levelFor(1_000_000L, 20, 1));
    }
}
