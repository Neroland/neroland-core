package za.co.neroland.nerolandcore.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

class WeathersTest {

    @AfterEach
    void nobody() {
        Weathers.setProvider(null);
    }

    @Test
    void withoutAProviderThereIsNoWind() {
        assertFalse(Weathers.travels(null));
        assertEquals(0, Weathers.windX(null, 1, 2));
        assertEquals(0, Weathers.windZ(null, 1, 2));
        assertFalse(Weathers.start(null, BlockPos.ZERO, null, 100));
    }

    @Test
    void aProviderAnswersForItsWorlds() {
        Weathers.setProvider(new Fake(0.5F, true));
        assertTrue(Weathers.travels(null));
        assertEquals(0.5F, Weathers.windX(null, 1, 2));
        assertEquals(0.5F, Weathers.rain(null, 1, 2));
        assertEquals(240, Weathers.stormIn(null, 1, 2));
        assertTrue(Weathers.start(null, BlockPos.ZERO, null, 100));
        Weathers.setProvider(new Fake(0.5F, false));
        assertEquals(0, Weathers.windX(null, 1, 2));
    }

    @Test
    void oddAnswersAreCutToSize() {
        Weathers.setProvider(new Fake(7, true));
        assertEquals(1, Weathers.rain(null, 1, 2));
        Weathers.setProvider(new Fake(Float.NaN, true));
        assertEquals(0, Weathers.rain(null, 1, 2));
        assertEquals(0, Weathers.windX(null, 1, 2));
    }

    /** Says the same about every place. */
    private record Fake(float value, boolean everywhere) implements WeatherProvider {

        @Override
        public boolean covers(Level level) {
            return everywhere;
        }

        @Override
        public float windX(Level level, double x, double z) {
            return value;
        }

        @Override
        public float windZ(Level level, double x, double z) {
            return value;
        }

        @Override
        public float rain(Level level, double x, double z) {
            return value;
        }

        @Override
        public float storm(Level level, double x, double z) {
            return value;
        }

        @Override
        public int stormIn(ServerLevel level, double x, double z) {
            return 240;
        }

        @Override
        public boolean start(ServerLevel level, BlockPos pos, Identifier kind, int ticks) {
            return true;
        }
    }
}
