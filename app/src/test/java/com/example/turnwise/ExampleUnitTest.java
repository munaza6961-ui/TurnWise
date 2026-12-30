package com.example.turnwise;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void queueEstimatedWait_isWaitingTimesAverage() {
        QueueItem queue = new QueueItem(1L, "Test Queue", 6, 5, true);
        assertEquals(30, queue.getEstimatedWait());
    }

    @Test
    public void closedQueueKeepsStatusWhenValuesChange() {
        QueueItem queue = new QueueItem(1L, "Test Queue", 2, 8, false);
        queue.setWaiting(4);
        queue.setOpen(true);
        assertEquals(4, queue.getWaiting());
        assertTrue(queue.isOpen());
    }

    @Test
    public void ownershipMatch_isCaseInsensitiveAndRequiresOwnerName() {
        QueueItem queue = new QueueItem(1L, "Dr. Ahmed, Room 1", 4, 10, true);
        assertTrue(queue.isOwnedBy("dr. ahmed"));
        assertTrue(queue.isOwnedBy("AHMED"));
        assertFalse(queue.isOwnedBy("Sara"));
        assertFalse(queue.isOwnedBy(""));
    }

    @Test
    public void explicitQueueOwner_takesPrecedenceOverQueueName() {
        QueueItem queue = new QueueItem(
                1L, "Dr. Sara, Dental Clinic", 2, 15, true, "Munaza Manzoor");
        assertTrue(queue.isOwnedBy("munaza manzoor"));
        assertFalse(queue.isOwnedBy("Sara"));
    }

    @Test
    public void queueToken_estimatesWaitFromPositionAhead() {
        QueueToken first = new QueueToken("Clinic", 1, 5, 10, true);
        QueueToken third = new QueueToken("Clinic", 3, 5, 10, true);
        assertEquals(0, first.getEstimatedWait());
        assertEquals(20, third.getEstimatedWait());
    }

    @Test
    public void demoAccounts_canSwitchBetweenUserAndDoctorPortals() {
        assertTrue(UserStore.authenticate(UserStore.DEMO_DOCTOR_EMAIL, UserStore.DEMO_PASSWORD));
        assertEquals(UserStore.DEMO_DOCTOR_NAME, UserStore.name);
        assertTrue(UserStore.isDoctor());

        assertTrue(UserStore.authenticate(UserStore.DEMO_USER_EMAIL, UserStore.DEMO_PASSWORD));
        assertEquals(UserStore.DEMO_USER_NAME, UserStore.name);
        assertFalse(UserStore.isDoctor());
    }
}