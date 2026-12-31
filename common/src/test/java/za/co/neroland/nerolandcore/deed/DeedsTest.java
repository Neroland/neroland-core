package za.co.neroland.nerolandcore.deed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

/** What a deed may hold, and that one broken listener never stops the others or the reporting mod. */
class DeedsTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final Identifier SITE = Identifier.fromNamespaceAndPath("test", "site_cleared");

    @Test
    void aDeedHasAnAmountAndMayHaveATime() {
        assertThrows(IllegalArgumentException.class, () -> new Deed(PLAYER, SITE, 0, Deed.UNTIMED));
        assertFalse(new Deed(PLAYER, SITE, 1, Deed.UNTIMED).timed());
        assertFalse(new Deed(PLAYER, SITE, 1, -5L).timed());
        assertTrue(new Deed(PLAYER, SITE, 1, 200L).timed());
    }

    @Test
    void aDeedNeverPrintsItsPlayer() {
        String printed = new Deed(PLAYER, SITE, 3, 200L).toString();
        assertFalse(printed.contains(PLAYER.toString()));
        assertEquals("Deed[test:site_cleared x3, 200 ticks]", printed);
    }

    @Test
    void aBrokenListenerIsSkipped() {
        List<Deed> heard = new ArrayList<>();
        DeedListener broken = (server, deed) -> {
            throw new IllegalStateException("broken");
        };
        DeedListener good = (server, deed) -> heard.add(deed);
        Deeds.listen(broken);
        Deeds.listen(good);
        try {
            Deed deed = new Deed(PLAYER, SITE, 2, Deed.UNTIMED);
            Deeds.dispatch(null, deed);
            assertEquals(List.of(deed), heard);
        } finally {
            Deeds.forget(broken);
            Deeds.forget(good);
        }
    }

    @Test
    void withoutAServerNothingIsReported() {
        List<Deed> heard = new ArrayList<>();
        DeedListener good = (server, deed) -> heard.add(deed);
        Deeds.listen(good);
        try {
            Deeds.report(null, PLAYER, SITE, 1, Deed.UNTIMED);
            assertTrue(heard.isEmpty());
        } finally {
            Deeds.forget(good);
        }
    }
}
