package za.co.neroland.nerolandcore.party;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Who plays together, with and without a mod that knows. */
class PartiesTest {

    private static final UUID ONE = new UUID(0, 1);
    private static final UUID TWO = new UUID(0, 2);
    private static final UUID STRANGER = new UUID(0, 3);

    @AfterEach
    void forget() {
        Parties.setProvider(null);
    }

    @Test
    void withoutAProviderNobodyIsInAParty() {
        assertFalse(Parties.available());
        assertEquals(Set.of(), Parties.membersOf(null, ONE));
        assertFalse(Parties.together(null, ONE, TWO));
    }

    @Test
    void onlyMembersOfOnePartyAreTogether() {
        Parties.setProvider((server, player) ->
                player.equals(ONE) ? Set.of(TWO) : player.equals(TWO) ? Set.of(ONE) : Set.of());
        assertTrue(Parties.available());
        assertTrue(Parties.together(null, ONE, TWO));
        assertTrue(Parties.together(null, TWO, ONE));
        assertFalse(Parties.together(null, ONE, STRANGER));
        assertFalse(Parties.together(null, ONE, ONE));
        assertFalse(Parties.together(null, null, TWO));
    }

    @Test
    void aFailingProviderMeansNoParty() {
        Parties.setProvider((server, player) -> {
            throw new IllegalStateException("broken on purpose");
        });
        assertEquals(Set.of(), Parties.membersOf(null, ONE));
        assertFalse(Parties.together(null, ONE, TWO));
    }
}
