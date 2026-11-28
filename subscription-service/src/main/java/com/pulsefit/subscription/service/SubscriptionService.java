package com.pulsefit.subscription.service;

import com.pulsefit.subscription.client.MemberClient;
import com.pulsefit.subscription.dto.ActiveSubscriptionDto;
import com.pulsefit.subscription.dto.AssignPlanRequest;
import com.pulsefit.subscription.dto.MemberDto;
import com.pulsefit.subscription.entity.MembershipPlan;
import com.pulsefit.subscription.entity.Subscription;
import com.pulsefit.subscription.repository.MembershipPlanRepository;
import com.pulsefit.subscription.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionService {

    @Autowired
    private MembershipPlanRepository planRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private MemberClient memberClient;

    public MembershipPlan createPlan(MembershipPlan plan) {
        if (planRepository.existsByPlanCode(plan.getPlanCode())) {
            throw new IllegalArgumentException("Plan with code already exists: " + plan.getPlanCode());
        }
        return planRepository.save(plan);
    }

    public List<MembershipPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public Optional<MembershipPlan> getPlanById(Long id) {
        return planRepository.findById(id);
    }

    public MembershipPlan updatePlan(Long id, MembershipPlan planDetails) {
        MembershipPlan plan = planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + id));
        plan.setName(planDetails.getName());
        plan.setDescription(planDetails.getDescription());
        plan.setTier(planDetails.getTier());
        plan.setPrice(planDetails.getPrice());
        plan.setDurationDays(planDetails.getDurationDays());
        plan.setAllowedFacilityIds(planDetails.getAllowedFacilityIds());
        return planRepository.save(plan);
    }

    public void deletePlan(Long id) {
        if (!planRepository.existsById(id)) {
            throw new IllegalArgumentException("Plan not found with id: " + id);
        }
        planRepository.deleteById(id);
    }

    public Subscription assignPlan(AssignPlanRequest request) {
        MemberDto member;
        try {
            member = memberClient.getMemberById(request.getMemberId());
        } catch (Exception e) {
            throw new IllegalArgumentException("Member Service lookup failed for memberId " + request.getMemberId() + ": " + e.getMessage());
        }

        if (member == null) {
            throw new IllegalArgumentException("Member not found with id: " + request.getMemberId());
        }

        if (!"ACTIVE".equalsIgnoreCase(member.getStatus())) {
            throw new IllegalStateException("Cannot assign plan to inactive or suspended member: " + member.getMemberCode());
        }

        MembershipPlan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found with id: " + request.getPlanId()));

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(plan.getDurationDays());

        Subscription subscription = new Subscription(
                member.getId(),
                member.getMemberCode(),
                plan.getId(),
                plan.getName(),
                plan.getTier(),
                plan.getAllowedFacilityIds(),
                startDate,
                endDate,
                request.isAutoRenew()
        );

        return subscriptionRepository.save(subscription);
    }

    public Subscription renewSubscription(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found with id: " + subscriptionId));

        MembershipPlan plan = planRepository.findById(subscription.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Associated plan not found with id: " + subscription.getPlanId()));

        LocalDate today = LocalDate.now();
        LocalDate baseDate = subscription.getEndDate().isAfter(today) ? subscription.getEndDate() : today;
        LocalDate newEndDate = baseDate.plusDays(plan.getDurationDays());

        subscription.setEndDate(newEndDate);
        subscription.setStatus("ACTIVE");
        subscription.setRenewalCount(subscription.getRenewalCount() + 1);

        return subscriptionRepository.save(subscription);
    }

    public ActiveSubscriptionDto getActiveSubscriptionForMember(Long memberId) {
        List<Subscription> activeList = subscriptionRepository.findActiveSubscriptionsByMemberId(memberId, LocalDate.now());
        if (activeList.isEmpty()) {
            return ActiveSubscriptionDto.inactive(memberId, null, "NO_ACTIVE_SUBSCRIPTION");
        }

        Subscription sub = activeList.get(0);
        return new ActiveSubscriptionDto(
                true,
                sub.getId(),
                sub.getMemberId(),
                sub.getMemberCode(),
                sub.getPlanName(),
                sub.getPlanTier(),
                sub.getAllowedFacilityIds(),
                sub.getStartDate(),
                sub.getEndDate(),
                sub.getStatus()
        );
    }

    public ActiveSubscriptionDto getActiveSubscriptionForMemberCode(String memberCode) {
        List<Subscription> activeList = subscriptionRepository.findActiveSubscriptionsByMemberCode(memberCode, LocalDate.now());
        if (activeList.isEmpty()) {
            return ActiveSubscriptionDto.inactive(null, memberCode, "NO_ACTIVE_SUBSCRIPTION");
        }

        Subscription sub = activeList.get(0);
        return new ActiveSubscriptionDto(
                true,
                sub.getId(),
                sub.getMemberId(),
                sub.getMemberCode(),
                sub.getPlanName(),
                sub.getPlanTier(),
                sub.getAllowedFacilityIds(),
                sub.getStartDate(),
                sub.getEndDate(),
                sub.getStatus()
        );
    }

    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    public Optional<Subscription> getSubscriptionById(Long id) {
        return subscriptionRepository.findById(id);
    }

    public int checkAndExpireOverdueSubscriptions() {
        List<Subscription> expired = subscriptionRepository.findByStatusAndEndDateBefore("ACTIVE", LocalDate.now());
        for (Subscription sub : expired) {
            sub.setStatus("EXPIRED");
            subscriptionRepository.save(sub);
        }
        return expired.size();
    }
}
