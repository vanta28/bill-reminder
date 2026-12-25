package com.peaz.reminder.payment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.peaz.reminder.subscription.Subscription;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="payments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"subscription_id","dueDate"}))
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(precision = 12,scale = 2,nullable = false)
    private BigDecimal amount;

    private Instant paidAt= Instant.now();

    protected Payment(){

    }

    public Payment(Subscription subscription, LocalDate dueDate, BigDecimal amount) {
        this.subscription = subscription;
        this.dueDate = dueDate;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public void setSubscription(Subscription subscription) {
        this.subscription = subscription;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }
}
