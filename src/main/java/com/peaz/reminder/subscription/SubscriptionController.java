package com.peaz.reminder.subscription;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/subscription")
public class SubscriptionController {
    private SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService){
        this.subscriptionService=subscriptionService;
    }

    @GetMapping
    public List<Subscription> getAll(){
        return subscriptionService.findAll();
    }

    @GetMapping("/{id}")
    public Subscription getById(@PathVariable Long id){
        return subscriptionService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Subscription create(@Valid @RequestBody Subscription s){
        return subscriptionService.create(s);
    }

    @PutMapping("/{id}")
    public Subscription update(@PathVariable Long id, @RequestBody Subscription s){
        return subscriptionService.update(id,s);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        subscriptionService.deactivate(id);
    }
}
