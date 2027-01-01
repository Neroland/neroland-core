package za.co.neroland.nerolandcore.economy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Who is paid: the chosen company while it can be, and the owner in every other case. */
class BusinessesTest {

    private static final UUID OWNER = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID STRANGER = UUID.fromString("00000000-0000-4000-8000-000000000002");
    private static final Business FERRY = new Business(UUID.fromString("00000000-0000-8000-8000-00000000000a"), "Ferry Line");
    private static final Business DINER = new Business(UUID.fromString("00000000-0000-8000-8000-00000000000b"), "The Diner");

    @AfterEach
    void forget() {
        Businesses.setProvider(null);
    }

    private static void open(Business... businesses) {
        List<Business> all = List.of(businesses);
        Businesses.setProvider(new BusinessProvider() {
            @Override
            public List<Business> of(UUID player) {
                return player.equals(OWNER) ? all : List.of();
            }

            @Override
            public Optional<Business> find(UUID account) {
                return all.stream().filter(each -> each.account().equals(account)).findFirst();
            }
        });
    }

    @Test
    void withoutAProviderTheOwnerIsPaid() {
        assertFalse(Businesses.available());
        assertEquals(List.of(), Businesses.of(OWNER));
        assertEquals(OWNER, Businesses.payee(OWNER, FERRY.account()));
        assertNull(Businesses.next(OWNER, null));
        assertNull(Businesses.next(OWNER, FERRY.account()));
    }

    @Test
    void theChosenCompanyIsPaidWhileTheOwnerBelongsToIt() {
        open(FERRY, DINER);
        assertTrue(Businesses.available());
        assertEquals(DINER.account(), Businesses.payee(OWNER, DINER.account()));
        assertEquals(OWNER, Businesses.payee(OWNER, null));
        assertEquals(STRANGER, Businesses.payee(STRANGER, DINER.account()));
        open(FERRY);
        assertEquals(OWNER, Businesses.payee(OWNER, DINER.account()), "the company has closed");
    }

    @Test
    void oneButtonStepsThroughEveryChoice() {
        open(FERRY, DINER);
        UUID first = Businesses.next(OWNER, null);
        UUID second = Businesses.next(OWNER, first);
        assertEquals(FERRY.account(), first);
        assertEquals(DINER.account(), second);
        assertNull(Businesses.next(OWNER, second));
    }

    @Test
    void aBrokenProviderPaysTheOwner() {
        Businesses.setProvider(new BusinessProvider() {
            @Override
            public List<Business> of(UUID player) {
                throw new IllegalStateException("broken");
            }

            @Override
            public Optional<Business> find(UUID account) {
                throw new IllegalStateException("broken");
            }
        });
        assertEquals(OWNER, Businesses.payee(OWNER, FERRY.account()));
        assertEquals(Optional.empty(), Businesses.find(FERRY.account()));
    }

    @Test
    void aBusinessNeverPrintsItsName() {
        assertFalse(FERRY.toString().contains("Ferry"));
    }
}
