package com.peaz.reminder.reminder;

import com.peaz.reminder.notification.NotificationSender;
import com.peaz.reminder.subscription.Subscription;
import com.peaz.reminder.subscription.SubscriptionRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);

    private final ReminderRepository reminders;
    private final SubscriptionRepository subscriptions;
    private final NotificationSender sender;
    private final int sendHour;

    public ReminderService(ReminderRepository reminders,
                           SubscriptionRepository subscriptions,
                           NotificationSender sender,
                           @Value("${reminder.send-hour:9}") int sendHour) {
        this.reminders = reminders;
        this.subscriptions = subscriptions;
        this.sender = sender;
        this.sendHour = sendHour;
    }

    @Transactional
    public void run() {
        createPendingReminders();
        sendPendingReminders();
    }

    private void createPendingReminders() {
        for (Subscription s : subscriptions.findByActiveTrue()) {
            ZoneId zone = ZoneId.of(s.getUser().getTimeZone());
            LocalDate today = LocalDate.now(zone);
            LocalDate windowStart = s.getNextDueDate().minusDays(s.getRemindDaysBefore());

            if (today.isBefore(windowStart)) {
                continue;
            }
            if (reminders.existsBySubscription_IdAndDueDate(s.getId(), s.getNextDueDate())) {
                continue;
            }
            reminders.save(new Reminder(s, s.getNextDueDate()));
        }
    }

    private void sendPendingReminders() {
        for (Reminder r : reminders.findByStatus(ReminderStatus.PENDING)) {
            Subscription s = r.getSubscription();
            if (!s.isActive()) {
                continue;
            }
            ZoneId zone = ZoneId.of(s.getUser().getTimeZone());
            if (ZonedDateTime.now(zone).getHour() < sendHour) {
                continue;
            }
            try {
                sender.send(String.valueOf(s.getUser().getTelegramChatId()), buildMessage(s, r));
                r.markSent();
            } catch (Exception e) {
                r.recordFailure();
                log.warn("Could not send reminder {}: {}", r.getId(), e.getMessage());
            }
        }
    }

    private String buildMessage(Subscription s, Reminder r) {
        return s.getName() + " (" + s.getAmount() + " " + s.getCurrency()
                + ") is due on " + r.getDueDate() + ".";
    }
}