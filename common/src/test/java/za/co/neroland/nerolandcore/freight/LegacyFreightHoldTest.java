package za.co.neroland.nerolandcore.freight;

//? if <1.20.5 {
/*import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicInteger;

import com.mojang.serialization.JsonOps;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/^* The hold and the conformance harness on real items; the older lines are where a plain JVM has them ready. ^/
class LegacyFreightHoldTest {

    private static final FreightPlace HERE = FreightTest.HERE;
    private static final FreightPlace THERE = FreightTest.THERE;
    private static final FreightPlace NOWHERE = new FreightPlace(FreightTest.HOME, new BlockPos(9000, 64, 0), 8);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @AfterEach
    void reset() {
        Freight.clearForTest();
    }

    private static List<ItemStack> goods() {
        ItemStack named = new ItemStack(Items.DIAMOND_PICKAXE);
        named.setDamageValue(7);
        return List.of(new ItemStack(Items.BREAD, 64), named);
    }

    @Test
    void goodsComeOutOnceAndOnlyAtAnEnd() {
        AtomicInteger changes = new AtomicInteger();
        FreightHold hold = new FreightHold();
        hold.onChange(changes::incrementAndGet);
        long number = hold.accept(HERE, THERE, goods(), "red line").getAsLong();
        assertTrue(hold.collect(number).isEmpty());
        assertFalse(hold.arrive(number), "it has not left yet");
        assertTrue(hold.depart(number, 100, 300, "red line"));
        assertFalse(hold.recall(number), "it has left");
        assertEquals(0, hold.tick(299));
        assertTrue(hold.delay(number, 400));
        assertEquals(0, hold.tick(399));
        assertEquals(1, hold.tick(400));
        assertEquals(new FreightStatus(FreightState.ARRIVED, 100, 400), hold.status(number));
        assertEquals(2, hold.collect(number).size());
        assertTrue(hold.collect(number).isEmpty());
        assertTrue(hold.isEmpty());
        assertEquals(5, changes.get());
    }

    @Test
    void whatCannotBeDeliveredGoesBack() {
        FreightHold hold = new FreightHold();
        long waiting = hold.accept(HERE, THERE, goods(), "").getAsLong();
        long moving = hold.accept(HERE, THERE, goods(), "").getAsLong();
        hold.depart(moving, 5, FreightStatus.NO_TIME, "");
        assertEquals(0, hold.tick(Long.MAX_VALUE), "no timetable");
        assertTrue(hold.turnBack(waiting));
        assertTrue(hold.turnBack(moving));
        assertFalse(hold.turnBack(moving));
        assertEquals(FreightState.RETURNED, hold.status(moving).state());
        assertEquals(2, hold.collect(waiting).size());
    }

    @Test
    void onlyWholeStacksAreTakenAndTheHoldHasALimit() {
        FreightHold hold = new FreightHold();
        assertTrue(hold.accept(HERE, THERE, List.of(), "").isEmpty());
        assertTrue(hold.accept(HERE, THERE, List.of(ItemStack.EMPTY), "").isEmpty());
        assertTrue(hold.accept(HERE, THERE, List.of(new ItemStack(Items.BREAD, 65)), "").isEmpty());
        for (int i = 0; i < FreightHold.MAX_SHIPMENTS; i++) {
            assertTrue(hold.accept(HERE, THERE, goods(), "").isPresent());
        }
        assertTrue(hold.accept(HERE, THERE, goods(), "").isEmpty());
    }

    @Test
    void itSurvivesASaveAndNeverReusesANumber() {
        FreightHold hold = new FreightHold();
        long first = hold.accept(HERE, THERE, goods(), "pad 4").getAsLong();
        hold.depart(first, 10, 20, "pad 4");
        long second = hold.accept(HERE, THERE, goods(), "").getAsLong();
        hold.recall(second);
        hold.collect(second);
        FreightHold read = FreightHold.CODEC.parse(JsonOps.INSTANCE,
                FreightHold.CODEC.encodeStart(JsonOps.INSTANCE, hold).result().orElseThrow()).result().orElseThrow();
        assertEquals("pad 4", read.get(first).carrier());
        assertEquals(new FreightStatus(FreightState.MOVING, 10, 20), read.status(first));
        assertTrue(ItemStack.matches(goods().get(1), read.get(first).goods().get(1)));
        assertEquals(second + 1, read.accept(HERE, THERE, goods(), "").getAsLong());
    }

    @Test
    void theHarnessPassesAGoodProviderAndCatchesAGreedyOne() {
        HoldProvider good = new HoldProvider(false);
        new FreightConformance(good, null, HERE, THERE, NOWHERE, LegacyFreightHoldTest::goods).verify(good::deliver);
        assertTrue(good.hold.isEmpty());

        HoldProvider greedy = new HoldProvider(true);
        assertThrows(AssertionError.class, () -> new FreightConformance(greedy, null, HERE, THERE, NOWHERE,
                LegacyFreightHoldTest::goods).verify(greedy::deliver));
    }

    @Test
    void shippingThroughTheRegistryKeepsToTheQuote() {
        HoldProvider provider = new HoldProvider(false);
        Freight.register(provider);
        assertTrue(Freight.ship(null, provider.id(), HERE, NOWHERE, goods()).isEmpty());
        assertTrue(Freight.ship(null, provider.id(), HERE, THERE,
                List.of(new ItemStack(Items.BREAD), new ItemStack(Items.BREAD), new ItemStack(Items.BREAD))).isEmpty());
        FreightTicket ticket = Freight.ship(null, provider.id(), HERE, THERE, goods()).orElseThrow();
        assertTrue(Freight.recall(null, ticket));
        assertEquals(2, Freight.collect(null, ticket).size());
        assertTrue(Freight.collect(null, ticket).isEmpty());
    }

    private static final class HoldProvider implements FreightProvider {
        final FreightHold hold = new FreightHold();
        private final boolean greedy;

        HoldProvider(boolean greedy) {
            this.greedy = greedy;
        }

        void deliver(long number) {
            this.hold.depart(number, 0, FreightStatus.NO_TIME, "");
            this.hold.arrive(number);
        }

        @Override
        public Identifier id() {
            return FreightTest.id("hold");
        }

        @Override
        public String nameKey() {
            return "freighttest.hold";
        }

        @Override
        public Optional<FreightQuote> quote(MinecraftServer server, FreightPlace from, FreightPlace to) {
            return from.equals(HERE) && to.equals(THERE)
                    ? Optional.of(new FreightQuote(id(), 100, 2)) : Optional.empty();
        }

        @Override
        public OptionalLong accept(MinecraftServer server, FreightPlace from, FreightPlace to, List<ItemStack> goods) {
            return quote(server, from, to).isEmpty() ? OptionalLong.empty() : this.hold.accept(from, to, goods, "");
        }

        @Override
        public FreightStatus status(MinecraftServer server, long number) {
            return this.hold.status(number);
        }

        @Override
        public List<ItemStack> collect(MinecraftServer server, long number) {
            List<ItemStack> goods = this.hold.collect(number);
            return this.greedy && !goods.isEmpty() ? goods.subList(1, goods.size()) : goods;
        }

        @Override
        public boolean recall(MinecraftServer server, long number) {
            return this.hold.recall(number);
        }
    }
}
*///?}
