package com.peaz.reminder.subscription;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionService {

    private SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository){
        this.subscriptionRepository=subscriptionRepository;
    }

    public List<Subscription> findAll(){
        return subscriptionRepository.findByActiveTrue();
    }

    public Subscription findById(Long id){
        return subscriptionRepository.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Subscription not found"));
    }

    public Subscription create(Subscription s){
        s.setActive(true);
        s.setCurrency(s.getCurrency().toUpperCase());
        s.setAnchorDay(s.getNextDueDate().getDayOfMonth());
        return subscriptionRepository.save(s);
    }

    public Subscription update(Long id, Subscription changes){
        Subscription s = findById(id);
        s.setName(changes.getName());
        s.setAmount(changes.getAmount());
        s.setCurrency(changes.getCurrency().toUpperCase());
        s.setBillingCycle(changes.getBillingCycle());
        s.setNextDueDate(changes.getNextDueDate());
        s.setAnchorDay(changes.getNextDueDate().getDayOfMonth());
        s.setRemindDaysBefore(changes.getRemindDaysBefore());
        return subscriptionRepository.save(s);
    }

    public void deactivate(Long id) {
        Subscription s = findById(id);
        s.setActive(false);
        subscriptionRepository.save(s);
    }



}
