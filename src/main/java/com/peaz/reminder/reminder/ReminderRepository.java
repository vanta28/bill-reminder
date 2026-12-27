package com.peaz.reminder.reminder;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    boolean existsBySubscription_IdAndDueDate(Long subscriptionId, LocalDate dueDate);
    List<Reminder> findByStatus(ReminderStatus status);
}