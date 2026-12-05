package za.co.neroland.nerolandcore.client.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** The shared notification stack's queueing and timing (Core 1.28.0). */
class NotificationStackTest {

    private static List<String> shown(NotificationStack<String> stack) {
        return stack.visible().stream().map(NotificationStack.Slot::item).toList();
    }

    @Test
    void showsUpToTheCapAndQueuesTheRest() {
        NotificationStack<String> stack = new NotificationStack<>();
        for (String s : List.of("a", "b", "c", "d")) {
            stack.offer(s, 4_000L, null, 0);
        }
        stack.update(0L, false, 3);
        assertEquals(List.of("a", "b", "c"), shown(stack));
        assertEquals(1, stack.waiting());
    }

    @Test
    void aFinishedCardMakesRoomForTheNextAndHoldsAreCutWhileQueued() {
        NotificationStack<String> stack = new NotificationStack<>();
        stack.offer("a", 10_000L, null, 0);
        stack.offer("b", 10_000L, null, 0);
        stack.update(0L, false, 1);
        // b waits, so a holds only QUEUED_HOLD_MS.
        long total = NotificationStack.SLIDE_MS * 2 + NotificationStack.QUEUED_HOLD_MS;
        stack.update(total - 1, false, 1);
        assertEquals(List.of("a"), shown(stack));
        stack.update(total, false, 1);
        assertEquals(List.of("b"), shown(stack));
        // Nothing waits now, so b keeps its full hold.
        stack.update(total + NotificationStack.SLIDE_MS * 2 + 9_999L, false, 1);
        assertEquals(List.of("b"), shown(stack));
        stack.update(total + NotificationStack.SLIDE_MS * 2 + 10_000L, false, 1);
        assertTrue(stack.isEmpty());
    }

    @Test
    void waitingCardsWithTheSameKeyFold() {
        NotificationStack<String> stack = new NotificationStack<>();
        stack.offer("first", 4_000L, "k", 0);
        stack.update(0L, false, 1);
        stack.offer("second", 4_000L, "k", 0);
        stack.offer("third", 4_000L, "k", 2);
        stack.offer("other", 4_000L, "x", 0);
        // "first" is on screen and keeps its count; "second" waits and absorbs "third" (1 + 2).
        assertEquals(2, stack.waiting());
        assertEquals(0, stack.visible().get(0).more());
        stack.update(100_000L, false, 2);
        assertEquals(List.of("second", "other"), shown(stack));
        assertEquals(3, stack.visible().get(0).more());
    }

    @Test
    void theQueueIsCapped() {
        NotificationStack<String> stack = new NotificationStack<>();
        for (int i = 0; i < NotificationStack.MAX_WAITING + 5; i++) {
            stack.offer("n" + i, 4_000L, null, 0);
        }
        assertEquals(NotificationStack.MAX_WAITING, stack.waiting());
    }

    @Test
    void pausedCardsDoNotAge() {
        NotificationStack<String> stack = new NotificationStack<>();
        stack.offer("a", 4_000L, null, 0);
        stack.update(0L, false, 3);
        stack.update(1_000L, false, 3);
        stack.update(60_000L, true, 3);
        stack.update(60_000L, false, 3);
        assertEquals(1_000L, stack.visible().get(0).age(60_000L));
    }

    @Test
    void slideRisesHoldsAndFalls() {
        NotificationStack<String> stack = new NotificationStack<>();
        stack.offer("a", 4_000L, null, 0);
        stack.update(0L, false, 3);
        NotificationStack.Slot<String> slot = stack.visible().get(0);
        assertEquals(0.0F, stack.slide(slot, 0L));
        assertEquals(0.5F, stack.slide(slot, NotificationStack.SLIDE_MS / 2));
        assertEquals(1.0F, stack.slide(slot, 2_000L));
        assertEquals(0.0F, stack.slide(slot, NotificationStack.SLIDE_MS * 2 + 4_000L));
    }

    @Test
    void holdsAreClamped() {
        assertEquals(NotificationStack.MIN_HOLD_MS, NotificationStack.clampHold(0L));
        assertEquals(NotificationStack.MAX_HOLD_MS, NotificationStack.clampHold(Long.MAX_VALUE));
    }
}
