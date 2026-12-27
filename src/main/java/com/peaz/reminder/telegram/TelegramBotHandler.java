package com.peaz.reminder.telegram;

import com.peaz.reminder.payment.PaymentService;
import com.peaz.reminder.subscription.BillingCycle;
import com.peaz.reminder.subscription.Subscription;
import com.peaz.reminder.subscription.SubscriptionService;
import com.peaz.reminder.user.User;
import com.peaz.reminder.user.UserService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TelegramBotHandler {

    private static final String HELP = """
            Commands:
            /add Name Amount Currency CYCLE YYYY-MM-DD
              e.g. /add Netflix 199 INR MONTHLY 2027-01-05
              CYCLE is WEEKLY, MONTHLY, QUARTERLY or YEARLY
            /list - show your bills
            /paid ID - mark a bill as paid
            /help - show this message""";

    private final UserService users;
    private final SubscriptionService subscriptions;
    private final PaymentService payments;

    public TelegramBotHandler(UserService users, SubscriptionService subscriptions, PaymentService payments) {
        this.users = users;
        this.subscriptions = subscriptions;
        this.payments = payments;
    }

    public String handle(long chatId, String text) {
        String[] parts = text.trim().split("\\s+");
        String command = parts[0].toLowerCase().split("@")[0];
        User user = users.register(chatId, null);
        try {
            return switch (command) {
                case "/start" -> "Welcome! I remind you before your bills are due.\n\n" + HELP;
                case "/help" -> HELP;
                case "/add" -> add(user, parts);
                case "/list" -> list(user);
                case "/paid" -> paid(user, parts);
                default -> "I don't know that command. Send /help.";
            };
        } catch (ResponseStatusException e) {
            return e.getReason();
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return "Please check the format. Send /help for an example.";
        }
    }

    private String add(User user, String[] parts) {
        if (parts.length != 6) {
            return "Usage: /add Name Amount Currency CYCLE YYYY-MM-DD\nExample: /add Netflix 199 INR MONTHLY 2027-01-05";
        }
        BigDecimal amount = new BigDecimal(parts[2]);
        if (amount.signum() <= 0) {
            return "Amount must be more than 0.";
        }
        if (parts[3].length() != 3) {
            return "Currency must be 3 letters, like INR.";
        }
        Subscription s = new Subscription();
        s.setName(parts[1]);
        s.setAmount(amount);
        s.setCurrency(parts[3]);
        s.setBillingCycle(BillingCycle.valueOf(parts[4].toUpperCase()));
        s.setNextDueDate(LocalDate.parse(parts[5]));
        Subscription saved = subscriptions.create(s, user.getId());
        return "Added #" + saved.getId() + " " + saved.getName() + ", next due " + saved.getNextDueDate() + ".";
    }

    private String list(User user) {
        List<Subscription> bills = subscriptions.findAll(user.getId());
        if (bills.isEmpty()) {
            return "No bills yet. Add one with /add.";
        }
        return bills.stream()
                .map(b -> "#" + b.getId() + " " + b.getName() + " - " + b.getAmount() + " "
                        + b.getCurrency() + ", due " + b.getNextDueDate() + " (" + b.getBillingCycle() + ")")
                .collect(Collectors.joining("\n"));
    }

    private String paid(User user, String[] parts) {
        if (parts.length != 2) {
            return "Usage: /paid ID (see /list for IDs)";
        }
        long id = Long.parseLong(parts[1]);
        boolean owned = subscriptions.findAll(user.getId()).stream().anyMatch(b -> b.getId() == id);
        if (!owned) {
            return "I couldn't find bill #" + id + ".";
        }
        payments.markPaid(id);
        Subscription updated = subscriptions.findById(id);
        return "Marked #" + id + " as paid. Next due " + updated.getNextDueDate() + ".";
    }
}