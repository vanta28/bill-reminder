package com.peaz.reminder.reminder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.peaz.reminder.notification.NotificationSender;
import com.peaz.reminder.subscription.BillingCycle;
import com.peaz.reminder.subscription.Subscription;
import com.peaz.reminder.subscription.SubscriptionRepository;
import com.peaz.reminder.user.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReminderServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final ReminderRepository reminders = mock(ReminderRepository.class);
    private final SubscriptionRepository subscriptions = mock(SubscriptionRepository.class);
    private final NotificationSender sender = mock(NotificationSender.class);
    private final ReminderService service = new ReminderService(reminders, subscriptions, sender, 0);

    private LocalDate today() {
        return LocalDate.now(ZONE);
    }

    private Subscription bill(LocalDate due, int remindDaysBefore) {
        Subscription s = new Subscription();
        s.setName("Gym");
        s.setAmount(new BigDecimal("1500"));
        s.setCurrency("INR");
        s.setBillingCycle(BillingCycle.MONTHLY);
        s.setNextDueDate(due);
        s.setRemindDaysBefore(remindDaysBefore);
        s.setUser(new User(123L, "Asia/Kolkata"));
        return s;
    }

    @Test
    void createsReminderInsideTheWindow() {
        when(subscriptions.findByActiveTrue()).thenReturn(List.of(bill(today().plusDays(2), 3)));
        when(reminders.existsBySubscription_IdAndDueDate(any(), any())).thenReturn(false);

        service.run();

        verify(reminders).save(any(Reminder.class));
    }

    @Test
    void doesNotCreateReminderOutsideTheWindow() {
        when(subscriptions.findByActiveTrue()).thenReturn(List.of(bill(today().plusDays(30), 3)));

        service.run();

        verify(reminders, never()).save(any(Reminder.class));
    }

    @Test
    void doesNotCreateDuplicateReminder() {
        when(subscriptions.findByActiveTrue()).thenReturn(List.of(bill(today().plusDays(2), 3)));
        when(reminders.existsBySubscription_IdAndDueDate(any(), any())).thenReturn(true);

        service.run();

        verify(reminders, never()).save(any(Reminder.class));
    }

    @Test
    void sendsPendingReminderAndMarksItSent() {
        Reminder r = new Reminder(bill(today().plusDays(1), 3), today().plusDays(1));
        when(reminders.findByStatus(ReminderStatus.PENDING)).thenReturn(List.of(r));

        service.run();

        verify(sender).send(eq("123"), contains("Gym"));
        assertEquals(ReminderStatus.SENT, r.getStatus());
    }

    @Test
    void failedSendIsCountedAndStopsAfterThreeAttempts() {
        Reminder r = new Reminder(bill(today().plusDays(1), 3), today().plusDays(1));
        when(reminders.findByStatus(ReminderStatus.PENDING)).thenReturn(List.of(r));
        doThrow(new RuntimeException("Telegram is down")).when(sender).send(any(), any());

        service.run();
        assertEquals(1, r.getAttempts());
        assertEquals(ReminderStatus.PENDING, r.getStatus());

        service.run();
        service.run();
        assertEquals(3, r.getAttempts());
        assertEquals(ReminderStatus.FAILED, r.getStatus());
    }
}