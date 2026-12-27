package com.peaz.reminder.reminder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReminderTest {

    private Reminder newReminder() {
        return new Reminder(null, LocalDate.of(2027, 1, 5));
    }

    @Test
    void startsPendingWithNoAttempts() {
        Reminder r = newReminder();
        assertEquals(ReminderStatus.PENDING, r.getStatus());
        assertEquals(0, r.getAttempts());
        assertNull(r.getSentAt());
    }

    @Test
    void markSentSetsStatusAndTime() {
        Reminder r = newReminder();
        r.markSent();
        assertEquals(ReminderStatus.SENT, r.getStatus());
        assertNotNull(r.getSentAt());
    }

    @Test
    void staysPendingUntilThirdFailure() {
        Reminder r = newReminder();
        r.recordFailure();
        r.recordFailure();
        assertEquals(ReminderStatus.PENDING, r.getStatus());
        assertEquals(2, r.getAttempts());
    }

    @Test
    void becomesFailedAfterThirdFailure() {
        Reminder r = newReminder();
        r.recordFailure();
        r.recordFailure();
        r.recordFailure();
        assertEquals(ReminderStatus.FAILED, r.getStatus());
        assertEquals(3, r.getAttempts());
    }
}