package za.co.neroland.nerolandcore.tether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.tether.TetherRules.Spec;

class TetherRulesTest {

    private static final Spec CABLE = new Spec(10, 20, 0.05, 0.6);
    private static final double EPS = 1.0E-9;

    @Test
    void aSlackLineDoesNothing() {
        Vec3 velocity = new Vec3(1, 2, 3);
        assertSame(velocity, TetherRules.hold(new Vec3(10, 0, 0), velocity, Vec3.ZERO, CABLE));
    }

    @Test
    void aTautLineStopsTheOutwardSpeedAndKeepsTheSwing() {
        Vec3 after = TetherRules.hold(new Vec3(12, 0, 0), new Vec3(1, 0, 0.4), Vec3.ZERO, CABLE);
        assertEquals(-0.05, after.x, EPS);
        assertEquals(0.4, after.z, EPS);
    }

    @Test
    void thePullIsCappedButNeverBrakes() {
        assertEquals(-0.6, TetherRules.hold(new Vec3(12, 0, 0), new Vec3(-0.58, 0, 0), Vec3.ZERO, CABLE).x, EPS);
        assertEquals(-2, TetherRules.hold(new Vec3(12, 0, 0), new Vec3(-2, 0, 0), Vec3.ZERO, CABLE).x, EPS);
    }

    @Test
    void reelingEndsAtTheAnchor() {
        Vec3 position = new Vec3(0, 0, 15);
        Vec3 velocity = Vec3.ZERO;
        int ticks = 0;
        while (!TetherRules.arrived(position, Vec3.ZERO, 0.01) && ticks < 200) {
            velocity = TetherRules.reel(position, velocity, Vec3.ZERO, CABLE);
            // The game's own drag, so a fast arrival cannot fly past for ever.
            position = position.add(velocity);
            assertTrue(position.z > -0.7, "overshot to " + position.z);
            ticks++;
        }
        assertTrue(ticks < 60, "took " + ticks);
        assertEquals(Vec3.ZERO, TetherRules.reel(Vec3.ZERO, new Vec3(1, 1, 1), Vec3.ZERO, CABLE));
    }

    @Test
    void itSnapsAtItsBreakLengthAndOnNonsense() {
        assertFalse(TetherRules.snapped(Vec3.ZERO, new Vec3(19.9, 0, 0), CABLE));
        assertTrue(TetherRules.snapped(Vec3.ZERO, new Vec3(20, 0, 0), CABLE));
        assertTrue(TetherRules.snapped(Vec3.ZERO, new Vec3(Double.NaN, 0, 0), CABLE));
        assertThrows(IllegalArgumentException.class, () -> new Spec(10, 10, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Spec(Double.NaN, 10, 0, 0));
    }

    @Test
    void tensionRunsFromSlackToSnapping() {
        assertEquals(0, TetherRules.tension(Vec3.ZERO, new Vec3(5, 0, 0), CABLE), EPS);
        assertEquals(0.5, TetherRules.tension(Vec3.ZERO, new Vec3(15, 0, 0), CABLE), EPS);
        assertEquals(1, TetherRules.tension(Vec3.ZERO, new Vec3(50, 0, 0), CABLE), EPS);
    }

    @Test
    void theLighterBodyMovesMore() {
        assertEquals(0.75, TetherRules.share(1, 3), EPS);
        assertEquals(1, TetherRules.share(1, 3) + TetherRules.share(3, 1), EPS);
        assertEquals(1, TetherRules.share(5, Double.POSITIVE_INFINITY), EPS);
        assertEquals(0, TetherRules.share(Double.POSITIVE_INFINITY, 5), EPS);
    }
}
