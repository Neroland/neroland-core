package za.co.neroland.nerolandcore.energy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/** Sharing energy with other mods: nothing is made or lost at 1:1, and nothing is ever made at any other ratio. */
class EnergyBridgeTest {

    private static final double[] RATIOS = {1, 0.01, 0.1, 0.3, 0.5, 1.5, 2, 2.5, 3, 4, 10, 100};

    /** Another mod's battery, in its own units. */
    private static final class Battery implements ForeignEnergy {
        private long stored;
        private final long capacity;
        private final long rate;

        Battery(long stored, long capacity, long rate) {
            this.stored = stored;
            this.capacity = capacity;
            this.rate = rate;
        }

        @Override
        public long amount() {
            return this.stored;
        }

        @Override
        public long capacity() {
            return this.capacity;
        }

        @Override
        public long insert(long max, boolean simulate) {
            long moved = Math.min(max, Math.min(this.rate, this.capacity - this.stored));
            this.stored += simulate ? 0 : moved;
            return moved;
        }

        @Override
        public long extract(long max, boolean simulate) {
            long moved = Math.min(max, Math.min(this.rate, this.stored));
            this.stored -= simulate ? 0 : moved;
            return moved;
        }
    }

    private static EnergyBuffer buffer(int amount, int capacity, int rate) {
        EnergyBuffer buffer = new EnergyBuffer(capacity, rate, rate, () -> { });
        buffer.setRaw(amount);
        return buffer;
    }

    @Test
    void oneToOneMovesExactly() {
        Battery battery = new Battery(100, 1000, 50);
        NeroEnergyStorage nero = EnergyBridge.asNero(battery, () -> 1);
        assertEquals(50, nero.insert(80, true));
        assertEquals(100, battery.stored);
        assertEquals(30, nero.insert(30, false));
        assertEquals(50, nero.extract(70, false));
        assertEquals(80, battery.stored);
        assertEquals(80, nero.getAmount());
        assertEquals(1000, nero.getCapacity());
    }

    @Test
    void noRatioMakesEnergy() {
        Random random = new Random(7);
        for (double ratio : RATIOS) {
            for (int round = 0; round < 3000; round++) {
                EnergyBuffer buffer = buffer(random.nextInt(500), 500, 1 + random.nextInt(200));
                Battery battery = new Battery(random.nextInt(900), 900, 1 + random.nextInt(300));
                NeroEnergyStorage nero = EnergyBridge.asNero(battery, () -> ratio);
                double before = buffer.getAmount() * ratio + battery.stored;
                int max = 1 + random.nextInt(400);
                switch (random.nextInt(4)) {
                    case 0 -> { // as AdjacentEnergyPusher does it
                        long give = buffer.extract(max, true);
                        long moved = Math.min(give, give > 0 ? nero.insert(give, true) : 0);
                        if (moved > 0) {
                            assertEquals(moved, buffer.extract(moved, false));
                            assertEquals(moved, nero.insert(moved, false), "ratio " + ratio);
                        }
                    }
                    case 1 -> {
                        long want = buffer.insert(max, true);
                        long moved = nero.extract(want, true);
                        assertEquals(moved, nero.extract(want, false), "ratio " + ratio);
                        assertEquals(moved, buffer.insert(moved, false));
                    }
                    case 2 -> battery.stored -= check(max, EnergyBridge.receive(Math.min(max, battery.stored), ratio,
                            amount -> buffer.insert(amount, false)));
                    default -> battery.stored += check(max, EnergyBridge.give(max, ratio,
                            amount -> buffer.extract(amount, false)));
                }
                double after = buffer.getAmount() * ratio + battery.stored;
                assertTrue(after <= before + 1.0E-4, "ratio " + ratio + ": " + before + " became " + after);
                assertTrue(after >= before - Math.max(1, ratio) - 1.0E-4, "lost too much at ratio " + ratio);
                assertTrue(battery.stored >= 0);
            }
        }
    }

    private static long check(long max, long moved) {
        assertTrue(moved >= 0 && moved <= max);
        return moved;
    }

    @Test
    void takingLeavesNoFractionBehind() {
        Battery battery = new Battery(6, 100, 100);
        NeroEnergyStorage nero = EnergyBridge.asNero(battery, () -> 4);
        assertEquals(1, nero.extract(10, false));
        assertEquals(2, battery.stored);
    }

    @Test
    void connectsAtSmallRatios() {
        Battery battery = new Battery(5, 10, 10);
        NeroEnergyStorage nero = EnergyBridge.asNero(battery, () -> 0.01);
        assertEquals(0, nero.insert(1, true));
        assertTrue(nero.canReceive());
        assertTrue(nero.canExtract());
        assertFalse(EnergyBridge.asNero(new Battery(10, 10, 10), () -> 0.01).canReceive());
    }

    @Test
    void hugeAmountsDoNotOverflow() {
        assertEquals(Long.MAX_VALUE, EnergyBridge.toForeign(Long.MAX_VALUE, 100));
        assertEquals(100, EnergyBridge.give(100, 1, max -> max));
        NeroEnergyStorage endless = EnergyBridge.asNero(new Battery(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE),
                () -> 0.01);
        assertEquals(1000, endless.extract(1000, false));
    }

    @Test
    void waitingEnergyMovesOnlyWhenFinal() {
        EnergyBuffer buffer = buffer(100, 150, 1000);
        PendingEnergy side = new PendingEnergy(buffer, "here");
        PendingEnergy.Snapshot start = side.snapshot();
        assertEquals(50, side.room(80));
        side.insert(50);
        assertEquals(100, buffer.getAmount());
        assertEquals(150, side.amount());
        side.restore(start);
        assertEquals(100, side.amount());
        assertEquals(0, PendingEnergy.waitingPlaces());
        side.extract(side.available(30));
        side.commit();
        assertEquals(70, buffer.getAmount());
        assertEquals(0, PendingEnergy.waitingPlaces());
    }

    @Test
    void twoSidesOfABlockDoNotPromiseTheSameEnergy() {
        EnergyBuffer buffer = buffer(100, 150, 1000);
        PendingEnergy north = new PendingEnergy(buffer, "here");
        PendingEnergy south = new PendingEnergy(buffer, "here");
        PendingEnergy elsewhere = new PendingEnergy(buffer(100, 150, 1000), "there");
        north.extract(north.available(80));
        assertEquals(20, south.available(80));
        south.extract(20);
        assertEquals(0, north.available(1));
        assertEquals(80, elsewhere.available(80));
        north.commit();
        south.commit();
        assertEquals(0, buffer.getAmount());
        assertEquals(0, PendingEnergy.waitingPlaces());
    }

    @Test
    void blocksThatShareAStorageShareTheCount() {
        EnergyBuffer buffer = buffer(100, 150, 1000);
        NeroEnergyStorage shared = new NeroEnergyStorage() {
            @Override
            public long getAmount() {
                return buffer.getAmount();
            }

            @Override
            public long getCapacity() {
                return buffer.getCapacity();
            }

            @Override
            public long insert(long maxAmount, boolean simulate) {
                return buffer.insert(maxAmount, simulate);
            }

            @Override
            public long extract(long maxAmount, boolean simulate) {
                return buffer.extract(maxAmount, simulate);
            }

            @Override
            public Object sharedBy() {
                return buffer;
            }
        };
        PendingEnergy one = new PendingEnergy(shared, "one");
        PendingEnergy two = new PendingEnergy(shared, "two");
        one.extract(one.available(70));
        assertEquals(30, two.available(70));
        one.restore(new PendingEnergy.Snapshot(0, 0));
        assertEquals(70, two.available(70));
    }
}
