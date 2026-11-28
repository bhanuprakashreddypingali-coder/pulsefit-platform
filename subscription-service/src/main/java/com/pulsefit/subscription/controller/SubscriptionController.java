package com.pulsefit.subscription.controller;

import com.pulsefit.subscription.dto.ActiveSubscriptionDto;
import com.pulsefit.subscription.dto.AssignPlanRequest;
import com.pulsefit.subscription.entity.MembershipPlan;
import com.pulsefit.subscription.entity.Subscription;
import com.pulsefit.subscription.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @PostMapping("/plans")
    public ResponseEntity<?> createPlan(@RequestBody MembershipPlan plan) {
        try {
            MembershipPlan created = subscriptionService.createPlan(plan);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/plans")
    public ResponseEntity<List<MembershipPlan>> getAllPlans() {
        return ResponseEntity.ok(subscriptionService.getAllPlans());
    }

    @GetMapping("/plans/{id}")
    public ResponseEntity<?> getPlanById(@PathVariable Long id) {
        return subscriptionService.getPlanById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Plan not found with id: " + id)));
    }

    @PutMapping("/plans/{id}")
    public ResponseEntity<?> updatePlan(@PathVariable Long id, @RequestBody MembershipPlan plan) {
        try {
            MembershipPlan updated = subscriptionService.updatePlan(id, plan);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/plans/{id}")
    public ResponseEntity<?> deletePlan(@PathVariable Long id) {
        try {
            subscriptionService.deletePlan(id);
            return ResponseEntity.ok(Map.of("message", "Plan deleted successfully with id: " + id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/assign")
    public ResponseEntity<?> assignPlan(@RequestBody AssignPlanRequest request) {
        try {
            Subscription subscription = subscriptionService.assignPlan(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(subscription);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<?> renewSubscription(@PathVariable Long id) {
        try {
            Subscription renewed = subscriptionService.renewSubscription(id);
            return ResponseEntity.ok(renewed);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Subscription>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSubscriptionById(@PathVariable Long id) {
        return subscriptionService.getSubscriptionById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Subscription not found with id: " + id)));
    }

    @GetMapping("/member/{memberId}/active")
    public ResponseEntity<ActiveSubscriptionDto> getActiveSubscriptionForMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscriptionForMember(memberId));
    }

    @GetMapping("/member-code/{memberCode}/active")
    public ResponseEntity<ActiveSubscriptionDto> getActiveSubscriptionForMemberCode(@PathVariable String memberCode) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscriptionForMemberCode(memberCode));
    }

    @PostMapping("/check-expirations")
    public ResponseEntity<?> triggerExpirationCheck() {
        int expiredCount = subscriptionService.checkAndExpireOverdueSubscriptions();
        return ResponseEntity.ok(Map.of("message", "Expiration check completed", "expiredCount", expiredCount));
    }
}
