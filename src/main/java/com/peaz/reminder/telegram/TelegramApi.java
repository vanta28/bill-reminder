package com.peaz.reminder.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnExpression("!'${telegram.bot-token:}'.isEmpty()")
public class TelegramApi {

    private final RestClient client = RestClient.create("https://api.telegram.org");
    private final String token;

    public TelegramApi(@Value("${telegram.bot-token}") String token) {
        this.token = token;
    }

    public Telegram.UpdatesResponse getUpdates(long offset, int timeoutSeconds) {
        return client.get()
                .uri("/bot" + token + "/getUpdates?offset=" + offset + "&timeout=" + timeoutSeconds)
                .retrieve()
                .body(Telegram.UpdatesResponse.class);
    }
}