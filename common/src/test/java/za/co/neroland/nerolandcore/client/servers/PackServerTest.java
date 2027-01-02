package za.co.neroland.nerolandcore.client.servers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PackServerTest {

    private static final PackServer PACK = new PackServer("Pack", "play.example.com");
    private static final PackServer MOVED = new PackServer("Pack 2", "new.example.com");
    private static final PackServer FRIEND = new PackServer("Friend", "203.0.113.5:25570");

    private static final class FakeList implements PackServer.Listing {

        private final List<PackServer> entries = new ArrayList<>();

        private FakeList(PackServer... servers) {
            this.entries.addAll(List.of(servers));
        }

        @Override
        public int size() {
            return this.entries.size();
        }

        @Override
        public PackServer get(int index) {
            return this.entries.get(index);
        }

        @Override
        public void set(int index, PackServer server) {
            this.entries.set(index, server);
        }

        @Override
        public void add(PackServer server) {
            this.entries.add(server);
        }
    }

    @Test
    void theFirstTimeTheServerGoesAtTheEnd() {
        FakeList list = new FakeList(FRIEND);
        assertTrue(PACK.apply(null, list));
        assertEquals(List.of(FRIEND, PACK), list.entries);
    }

    @Test
    void aPlayerWhoAlreadyHasItGetsNoSecondEntry() {
        FakeList list = new FakeList(new PackServer("Mine", "Play.Example.com:25565"));
        assertFalse(PACK.apply(null, list));
        assertEquals(1, list.size());
    }

    @Test
    void aDeletedEntryStaysDeleted() {
        FakeList list = new FakeList(FRIEND);
        assertFalse(PACK.apply(PACK, list));
        assertFalse(MOVED.apply(PACK, list));
        assertEquals(List.of(FRIEND), list.entries);
    }

    @Test
    void theEntryFollowsANewAddress() {
        FakeList list = new FakeList(FRIEND, PACK);
        assertTrue(MOVED.apply(PACK, list));
        assertEquals(List.of(FRIEND, MOVED), list.entries);
    }

    @Test
    void aNameThePlayerGaveStays() {
        FakeList list = new FakeList(new PackServer("Evenings", "play.example.com"));
        assertTrue(MOVED.apply(PACK, list));
        assertEquals(List.of(new PackServer("Evenings", "new.example.com")), list.entries);
    }

    @Test
    void aMoveNeverMakesADuplicate() {
        FakeList list = new FakeList(PACK, new PackServer("Mine", "new.example.com"));
        assertFalse(MOVED.apply(PACK, list));
        assertEquals(PACK, list.get(0));
    }

    @Test
    void onlyAUsableServerIsRead() {
        assertEquals(PACK, PackServer.parse("{\"name\": \" Pack \", \"address\": \"play.example.com\", \"x\": 1}"));
        assertEquals(PACK, PackServer.parse(PACK.toJson()));
        for (String bad : List.of("", "nonsense{", "[]", "{}", "{\"name\":\"Pack\"}", "{\"name\":\"Pack\",\"address\":[]}",
                "{\"name\":\"Pack\",\"address\":\"two words\"}", "{\"name\":\"a\\nb\",\"address\":\"play.example.com\"}",
                "{\"name\":\"" + "x".repeat(65) + "\",\"address\":\"play.example.com\"}")) {
            assertNull(PackServer.parse(bad), bad);
        }
    }

    @Test
    void knowsItsOwnAddressHoweverItWasTyped() {
        assertTrue(PACK.isAt("play.example.com"));
        assertTrue(PACK.isAt(" Play.Example.com:25565"));
        assertFalse(PACK.isAt("play.example.com:25570"));
        assertFalse(PACK.isAt("play.example.com.evil.test"));
        assertFalse(PACK.isAt(null));
    }

    @Test
    void aStatusTooLongForDiscordStaysAsItWas() {
        assertEquals("y".repeat(128), PackServer.fitPresence("y".repeat(128), "x"));
        assertEquals("x", PackServer.fitPresence("y".repeat(129), "x"));
    }
}
