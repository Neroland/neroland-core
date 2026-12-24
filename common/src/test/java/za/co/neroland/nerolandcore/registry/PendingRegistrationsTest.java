package za.co.neroland.nerolandcore.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class PendingRegistrationsTest {
    @Test
    void attachesExistingAndLaterRegistrationsExactlyOnce() {
        var pending = new PendingRegistrations<String>();
        List<String> attached = new ArrayList<>();
        pending.add("nerotech", "blocks");
        pending.add("nerotech", "items");
        pending.attach("nerotech", attached::add);
        pending.attach("nerotech", attached::add);
        pending.add("nerotech", "tabs");
        assertEquals(List.of("blocks", "items", "tabs"), attached);
    }

    @Test
    void oneModNeverTakesAnothersRegistrations() {
        var pending = new PendingRegistrations<String>();
        List<String> tech = new ArrayList<>();
        List<String> security = new ArrayList<>();
        pending.add("nerosecurity", "security_hub");
        pending.add("nerotech", "grinder");
        pending.attach("nerotech", tech::add);
        assertEquals(List.of("grinder"), tech);
        assertEquals(List.of("nerosecurity"), pending.unattached());

        pending.attach("nerosecurity", security::add);
        pending.add("nerotech", "press");
        assertEquals(List.of("grinder", "press"), tech);
        assertEquals(List.of("security_hub"), security);
        assertEquals(List.of(), pending.unattached());
    }

    @Test
    void failedAttachmentRemainsPendingWithoutRepeatingSuccessfulOnes() {
        var pending = new PendingRegistrations<String>();
        List<String> attached = new ArrayList<>();
        pending.add("nerotech", "blocks");
        pending.add("nerotech", "items");
        pending.add("nerotech", "tabs");
        assertThrows(IllegalStateException.class, () -> pending.attach("nerotech", register -> {
            if (register.equals("items")) {
                throw new IllegalStateException("attachment failed");
            }
            attached.add(register);
        }));
        pending.attach("nerotech", attached::add);
        assertEquals(List.of("blocks", "items", "tabs"), attached);
    }

    @Test
    @Timeout(20)
    void parallelModConstructionKeepsEveryRegistrationOnItsOwnMod() throws Exception {
        var pending = new PendingRegistrations<Integer>();
        List<List<Integer>> attached = new ArrayList<>();
        var start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(8);
        try {
            List<Future<?>> tasks = new ArrayList<>();
            for (int mod = 0; mod < 8; mod++) {
                int base = mod * 1000;
                String modId = "mod" + mod;
                List<Integer> own = new ArrayList<>();
                attached.add(own);
                tasks.add(executor.submit(() -> {
                    start.await();
                    for (int entry = 0; entry < 1000; entry++) {
                        pending.add(modId, base + entry);
                        if (entry == 500) {
                            pending.attach(modId, own::add);
                        }
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> task : tasks) {
                task.get(15, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        for (int mod = 0; mod < 8; mod++) {
            int owner = mod;
            List<Integer> own = attached.get(mod);
            assertEquals(1000, own.size());
            assertEquals(1000, new HashSet<>(own).size());
            assertEquals(List.of(), own.stream().filter(entry -> entry / 1000 != owner).toList());
        }
    }
}
