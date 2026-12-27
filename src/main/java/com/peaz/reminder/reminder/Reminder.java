package com.peaz.reminder.reminder;

import com.peaz.reminder.subscription.Subscription;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "reminders",
        uniqueConstraints = @UniqueConstraint(columnNames = {"subscription_id", "dueDate"}))
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReminderStatus status = ReminderStatus.PENDING;

    private int attempts = 0;

    private Instant sentAt;

    public static final int MAX_ATTEMPTS = 3;

    protected Reminder() {
    }

    public Reminder(Subscription subscription, LocalDate dueDate) {
        this.subscription = subscription;
        this.dueDate = dueDate;
    }

    public void markSent() {
        this.status = ReminderStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void recordFailure() {
        this.attempts++;
        if (this.attempts >= MAX_ATTEMPTS) {
            this.status = ReminderStatus.FAILED;
        }
    }

    public Long getId() { return id; }
    public Subscription getSubscription() { return subscription; }
    public LocalDate getDueDate() { return dueDate; }
    public ReminderStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public Instant getSentAt() { return sentAt; }
}