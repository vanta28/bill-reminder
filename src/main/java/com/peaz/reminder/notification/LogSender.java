package com.peaz.reminder.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;

@Component
@ConditionalOnExpression("'${telegram.bot-token:}'.isEmpty()")
public class LogSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(LogSender.class);

    @Override
    public void send(String recipient, String message) {
        log.info("[LOG SENDER] to {}: {}", recipient, message);
    }
}