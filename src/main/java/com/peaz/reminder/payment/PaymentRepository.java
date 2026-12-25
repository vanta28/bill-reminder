package com.peaz.reminder.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment,Long> {
    boolean existsBySubscriptionIdAndDueDate(Long subscriptionId, LocalDate dueDate);
    List<Payment> findBySubscriptionIdOrderByDueDateDesc(Long subscriptionId);
}
