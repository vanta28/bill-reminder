package com.peaz.reminder.notification;

public interface NotificationSender {
    void send(String recipient, String message);
}
