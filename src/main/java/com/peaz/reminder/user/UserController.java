package com.peaz.reminder.user;

import com.peaz.reminder.user.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    public record RegisterRequest(@NotNull Long telegramChatId, String timezone) {
    }

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public User register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request.telegramChatId(), request.timezone());
    }
}