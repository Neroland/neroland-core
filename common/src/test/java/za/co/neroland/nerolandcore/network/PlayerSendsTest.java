package za.co.neroland.nerolandcore.network;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** One player whose send throws must never stop the others from being synced. */
class PlayerSendsTest {

    @Test
    void aThrowingPlayerIsSkippedAndTheRestAreStillSent() {
        List<String> sent = new ArrayList<>();
        int skipped = PlayerSends.forEach(List.of("a", "fake", "b", "fake", "c"), player -> {
            if (player.equals("fake")) {
                throw new NullPointerException("no channel");
            }
            sent.add(player);
        });
        assertEquals(2, skipped);
        assertEquals(List.of("a", "b", "c"), sent);
    }

    @Test
    void nothingIsSkippedWhenEverySendWorks() {
        List<String> sent = new ArrayList<>();
        assertEquals(0, PlayerSends.forEach(List.of("a", "b"), sent::add));
        assertEquals(List.of("a", "b"), sent);
    }

    @Test
    void anEmptyPlayerListSendsNothing() {
        assertEquals(0, PlayerSends.forEach(List.<String>of(), player -> {
            throw new IllegalStateException("must not be called");
        }));
    }
}
