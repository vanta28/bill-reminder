package com.peaz.reminder.user;

import java.time.DateTimeException;
import java.time.ZoneId;

import com.peaz.reminder.user.User;
import com.peaz.reminder.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public User register(Long telegramChatId, String timezone) {
        String zone = (timezone == null || timezone.isBlank()) ? "Asia/Kolkata" : timezone;
        try {
            ZoneId.of(zone);
        } catch (DateTimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown timezone: " + zone);
        }
        return repository.findByTelegramChatId(telegramChatId)
                .orElseGet(() -> repository.save(new User(telegramChatId, zone)));
    }

    public User findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}