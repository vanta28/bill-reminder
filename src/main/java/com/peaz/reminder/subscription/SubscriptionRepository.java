package com.peaz.reminder.subscription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    List<Subscription> findByActiveTrue();
    List<Subscription> findByUser_IdAndActiveTrue(Long userId);
}
