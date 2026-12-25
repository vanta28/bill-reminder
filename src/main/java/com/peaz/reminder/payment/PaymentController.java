package com.peaz.reminder.payment;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscription/{id}/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService){
        this.paymentService=paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment pay(@PathVariable Long id){
        return paymentService.markPaid(id);
    }

    @GetMapping
    public List<Payment> history(@PathVariable Long id){
        return paymentService.history(id);

    }


}
