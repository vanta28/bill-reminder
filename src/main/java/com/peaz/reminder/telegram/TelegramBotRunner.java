package com.peaz.reminder.telegram;

import com.peaz.reminder.notification.NotificationSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnExpression("!'${telegram.bot-token:}'.isEmpty()")
public class TelegramBotRunner {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotRunner.class);

    private final TelegramApi api;
    private final TelegramBotHandler handler;
    private final NotificationSender sender;

    public TelegramBotRunner(TelegramApi api, TelegramBotHandler handler, NotificationSender sender) {
        this.api = api;
        this.handler = handler;
        this.sender = sender;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        Thread thread = new Thread(this::poll, "telegram-poller");
        thread.setDaemon(true);
        thread.start();
    }

    private void poll() {
        long offset = 0;
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Telegram.UpdatesResponse response = api.getUpdates(offset, 30);
                if (response == null || response.result() == null) {
                    continue;
                }
                for (Telegram.Update update : response.result()) {
                    offset = update.updateId() + 1;
                    handle(update);
                }
            } catch (Exception e) {
                log.warn("Telegram polling failed: {}", e.getMessage());
                sleep(5000);
            }
        }
    }

    private void handle(Telegram.Update update) {
        if (update.message() == null || update.message().text() == null) {
            return;
        }
        long chatId = update.message().chat().id();
        try {
            String reply = handler.handle(chatId, update.message().text());
            sender.send(String.valueOf(chatId), reply);
        } catch (Exception e) {
            log.error("Could not handle message", e);
            sender.send(String.valueOf(chatId), "Something went wrong. Please try again.");
        }
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}