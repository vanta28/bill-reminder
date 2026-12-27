package com.peaz.reminder.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnExpression("!'${telegram.bot-token:}'.isEmpty()")
public class TelegramSender implements NotificationSender {

    private final RestClient client;
    private final String token;

    public TelegramSender(@Value("${telegram.bot-token}") String token) {
        this.token = token;
        this.client = RestClient.create("https://api.telegram.org");
    }

    @Override
    public void send(String recipient, String message) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("chat_id", recipient);
        form.add("text", message);

        client.post()
                .uri("/bot" + token + "/sendMessage")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .toBodilessEntity();
    }
}