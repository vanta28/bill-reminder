package com.peaz.reminder.subscription;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.PostMapping;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.peaz.reminder.user.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="subscriptions")
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    @Positive
    @Column(precision = 12, scale = 2,nullable = false)
    private BigDecimal amount;

    @NotNull
    @Size(min = 3,max = 3)
    @Column(length = 3, nullable = false)
    private String currency;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle;

    private int anchorDay;

    @NotNull
    private LocalDate nextDueDate;

    @Min(0)
    private int remindDaysBefore=3;

    private boolean active=true;

    private Instant createdAt=Instant.now();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Long getUserId() { return user.getId(); }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
    }

    public int getAnchorDay() {
        return anchorDay;
    }

    public void setAnchorDay(int anchorDay) {
        this.anchorDay = anchorDay;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public int getRemindDaysBefore() {
        return remindDaysBefore;
    }

    public void setRemindDaysBefore(int remindDaysBefore) {
        this.remindDaysBefore = remindDaysBefore;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
