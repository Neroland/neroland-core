package za.co.neroland.nerolandcore.oxygen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The breathable-air contract: fallbacks, the combination rules and the supply bounds. */
class BreathableAirTest {

    private static final Identifier SOURCE = Identifier.fromNamespaceAndPath("examplemod", "generator/1");
    private static final BlockPos ORIGIN = new BlockPos(0, 64, 0);

    @AfterEach
    void reset() {
        BreathableAir.clearForTest();
    }

    @Test
    void withoutAProviderEverythingIsBreathableAndNothingIsSupplied() {
        assertFalse(BreathableAir.active());
        assertFalse(BreathableAir.airless(null));
        assertEquals(BreathableAir.MAX_PRESSURE, BreathableAir.pressureAt(null, ORIGIN));
        assertTrue(BreathableAir.breathable(null, ORIGIN, "examplemod"));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, 8, 15, 100));
        assertFalse(BreathableAir.withdraw(null, SOURCE));
    }

    @Test
    void aProviderDecidesAndSuppliesCanBeIgnoredByNamespace() {
        FakeProvider provider = new FakeProvider(true, 2);
        BreathableAir.register(provider);
        BreathableAir.register(provider);
        assertTrue(BreathableAir.airless(null));
        assertFalse(BreathableAir.breathable(null, ORIGIN));

        assertTrue(BreathableAir.supply(null, SOURCE, ORIGIN, 8, 15, 100));
        assertEquals(15, BreathableAir.pressureAt(null, ORIGIN));
        assertTrue(BreathableAir.breathable(null, ORIGIN));
        assertEquals(2, BreathableAir.pressureAt(null, ORIGIN, "examplemod"));
        assertFalse(BreathableAir.breathable(null, ORIGIN, "examplemod"));

        assertTrue(BreathableAir.withdraw(null, SOURCE));
        assertEquals(2, BreathableAir.pressureAt(null, ORIGIN));
    }

    @Test
    void severalProvidersTakeTheHighestPressureAndAnyAirlessAnswer() {
        BreathableAir.register(new FakeProvider(false, 3));
        BreathableAir.register(new FakeProvider(true, 9));
        assertTrue(BreathableAir.airless(null));
        assertEquals(9, BreathableAir.pressureAt(null, ORIGIN));
    }

    @Test
    void aThrowingProviderIsSkipped() {
        BreathableAir.register(new BreathableAirProvider() {
            @Override
            public boolean airless(ServerLevel level) {
                throw new IllegalStateException("boom");
            }

            @Override
            public int pressureAt(ServerLevel level, BlockPos pos, String ignoredNamespace) {
                throw new IllegalStateException("boom");
            }

            @Override
            public boolean supply(ServerLevel level, Identifier source, BlockPos centre, int radius, int strength,
                    long durationTicks) {
                throw new IllegalStateException("boom");
            }

            @Override
            public boolean withdraw(ServerLevel level, Identifier source) {
                throw new IllegalStateException("boom");
            }
        });
        assertFalse(BreathableAir.airless(null));
        assertEquals(BreathableAir.MAX_PRESSURE, BreathableAir.pressureAt(null, ORIGIN));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, 8, 15, 100));
        BreathableAir.register(new FakeProvider(true, 4));
        assertEquals(4, BreathableAir.pressureAt(null, ORIGIN));
    }

    @Test
    void suppliesOutsideTheBoundsAreRefused() {
        FakeProvider provider = new FakeProvider(true, 0);
        BreathableAir.register(provider);
        assertFalse(BreathableAir.supply(null, null, ORIGIN, 8, 15, 100));
        assertFalse(BreathableAir.supply(null, SOURCE, null, 8, 15, 100));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, 0, 15, 100));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, BreathableAir.MAX_RADIUS + 1, 15, 100));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, 8, 16, 100));
        assertFalse(BreathableAir.supply(null, SOURCE, ORIGIN, 8, 15, BreathableAir.MAX_DURATION_TICKS + 1));
        assertTrue(provider.supplies.isEmpty());
    }

    /** A provider with one fixed ambient pressure and supplies that read full strength anywhere. */
    private static final class FakeProvider implements BreathableAirProvider {

        private final boolean airless;
        private final int ambient;
        private final Map<Identifier, Integer> supplies = new HashMap<>();

        FakeProvider(boolean airless, int ambient) {
            this.airless = airless;
            this.ambient = ambient;
        }

        @Override
        public boolean airless(ServerLevel level) {
            return this.airless;
        }

        @Override
        public int pressureAt(ServerLevel level, BlockPos pos, String ignoredNamespace) {
            int best = this.ambient;
            for (Map.Entry<Identifier, Integer> supply : this.supplies.entrySet()) {
                if (!supply.getKey().getNamespace().equals(ignoredNamespace)) {
                    best = Math.max(best, supply.getValue());
                }
            }
            return best;
        }

        @Override
        public boolean supply(ServerLevel level, Identifier source, BlockPos centre, int radius, int strength,
                long durationTicks) {
            this.supplies.put(source, strength);
            return true;
        }

        @Override
        public boolean withdraw(ServerLevel level, Identifier source) {
            return this.supplies.remove(source) != null;
        }
    }
}
