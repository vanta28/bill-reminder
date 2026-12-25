package com.peaz.reminder.payment;

import com.peaz.reminder.subscription.DueDateCalculator;
import com.peaz.reminder.subscription.Subscription;
import com.peaz.reminder.subscription.SubscriptionRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;

    public PaymentService(PaymentRepository paymentRepository,SubscriptionRepository subscriptionRepository){
        this.paymentRepository=paymentRepository;
        this.subscriptionRepository=subscriptionRepository;
    }

    @Transactional
    public Payment markPaid(Long subsId){
        Subscription s = subscriptionRepository.findById(subsId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found"));

        if(!s.isActive()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Subscription not found");
        }
        if(paymentRepository.existsBySubscriptionIdAndDueDate(subsId, s.getNextDueDate())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already paid for this due date");
        }
        Payment payment=paymentRepository.save(new Payment(s, s.getNextDueDate(),s.getAmount()));
        s.setNextDueDate(DueDateCalculator.next(s.getNextDueDate(),s.getBillingCycle(),s.getAnchorDay()));
        return payment;
    }


    public List<Payment> history(Long subsId) {
       subscriptionRepository.findById(subsId);
       return paymentRepository.findBySubscriptionIdOrderByDueDateDesc(subsId);
    }
}
