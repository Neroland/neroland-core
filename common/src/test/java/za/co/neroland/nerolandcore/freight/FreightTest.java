package za.co.neroland.nerolandcore.freight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

//? if <1.20.3 {
/*import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** The freight contract without real items: places, the order of quotes, and what a missing or broken provider does. */
class FreightTest {

    //? if <1.20.3 {
    /*static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    *///?}

    static final ResourceKey<Level> HOME = dim("home");
    static final ResourceKey<Level> MOON = dim("moon");
    static final FreightPlace HERE = new FreightPlace(HOME, new BlockPos(0, 64, 0), 32);
    static final FreightPlace THERE = new FreightPlace(MOON, new BlockPos(500, 80, -500), 48);

    static ResourceKey<Level> dim(String path) {
        return ResourceKey.create(Registries.DIMENSION, id(path));
    }

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("freighttest", path);
    }

    @AfterEach
    void reset() {
        Freight.clearForTest();
    }

    @Test
    void aPlaceIsASquareColumnInOneDimension() {
        assertTrue(HERE.contains(HOME, new BlockPos(32, -60, -32)));
        assertFalse(HERE.contains(HOME, new BlockPos(33, 64, 0)));
        assertFalse(HERE.contains(MOON, new BlockPos(0, 64, 0)));
        assertTrue(HERE.overlaps(new FreightPlace(HOME, new BlockPos(64, 0, 0), 32)));
        assertFalse(HERE.overlaps(new FreightPlace(HOME, new BlockPos(65, 0, 0), 32)));
        assertFalse(HERE.overlaps(new FreightPlace(MOON, new BlockPos(0, 64, 0), 32)));
        assertEquals(FreightPlace.MAX_RADIUS, new FreightPlace(HOME, BlockPos.ZERO, 9999).radius());
    }

    @Test
    void theQuickestTimedRunComesFirstAndACarrierWithoutATimetableLast() {
        Freight.register(new FakeProvider("ship", FreightQuote.NEXT_CARRIER));
        Freight.register(new FakeProvider("train", 900));
        Freight.register(new FakeProvider("rocket", 300));
        Freight.register(new FakeProvider("rocket", 1));
        assertEquals(List.of(id("rocket"), id("train"), id("ship")),
                Freight.quotes(null, HERE, THERE).stream().map(FreightQuote::provider).toList());
        assertEquals(300, Freight.quotes(null, HERE, THERE).get(0).ticks(), "a second provider with an id is ignored");
        assertEquals(Optional.of("freighttest.ship"), Freight.nameKey(id("ship")));
    }

    @Test
    void aBrokenProviderIsSkippedAndKeepsTheOthersWorking() {
        Freight.register(new BrokenProvider());
        Freight.register(new FakeProvider("train", 900));
        assertEquals(1, Freight.quotes(null, HERE, THERE).size());
        FreightTicket ticket = new FreightTicket(id("broken"), 1);
        assertEquals(FreightStatus.UNKNOWN, Freight.status(null, ticket));
        assertTrue(Freight.collect(null, ticket).isEmpty());
        assertFalse(Freight.recall(null, ticket));
    }

    @Test
    void withoutAProviderNothingShipsAndATicketIsKeptAsUnknown() {
        assertFalse(Freight.active());
        assertTrue(Freight.quotes(null, HERE, THERE).isEmpty());
        assertTrue(Freight.ship(null, id("train"), HERE, THERE, List.of()).isEmpty());
        assertEquals(FreightState.UNKNOWN, Freight.status(null, new FreightTicket(id("train"), 4)).state());
        assertTrue(Freight.nameKey(id("train")).isEmpty());
    }

    @Test
    void progressFollowsTheTimetable() {
        FreightStatus moving = new FreightStatus(FreightState.MOVING, 100, 300);
        assertEquals(0.0F, moving.progress(50));
        assertEquals(0.5F, moving.progress(200));
        assertEquals(1.0F, moving.progress(900));
        assertEquals(0.0F, new FreightStatus(FreightState.MOVING, 100, FreightStatus.NO_TIME).progress(200));
        assertEquals(1.0F, new FreightStatus(FreightState.RETURNED, 0, 0).progress(0));
    }

    private static class FakeProvider implements FreightProvider {
        private final String name;
        private final long ticks;

        FakeProvider(String name, long ticks) {
            this.name = name;
            this.ticks = ticks;
        }

        @Override
        public Identifier id() {
            return FreightTest.id(this.name);
        }

        @Override
        public String nameKey() {
            return "freighttest." + this.name;
        }

        @Override
        public Optional<FreightQuote> quote(MinecraftServer server, FreightPlace from, FreightPlace to) {
            return Optional.of(new FreightQuote(id(), this.ticks, 9));
        }

        @Override
        public OptionalLong accept(MinecraftServer server, FreightPlace from, FreightPlace to, List<ItemStack> goods) {
            return OptionalLong.empty();
        }

        @Override
        public FreightStatus status(MinecraftServer server, long number) {
            return FreightStatus.UNKNOWN;
        }

        @Override
        public List<ItemStack> collect(MinecraftServer server, long number) {
            return List.of();
        }

        @Override
        public boolean recall(MinecraftServer server, long number) {
            return false;
        }
    }

    private static final class BrokenProvider extends FakeProvider {
        BrokenProvider() {
            super("broken", 1);
        }

        @Override
        public Optional<FreightQuote> quote(MinecraftServer server, FreightPlace from, FreightPlace to) {
            throw new IllegalStateException("quote");
        }

        @Override
        public FreightStatus status(MinecraftServer server, long number) {
            throw new IllegalStateException("status");
        }

        @Override
        public List<ItemStack> collect(MinecraftServer server, long number) {
            throw new IllegalStateException("collect");
        }

        @Override
        public boolean recall(MinecraftServer server, long number) {
            throw new IllegalStateException("recall");
        }
    }
}
