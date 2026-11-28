package com.pulsefit.subscription.config;

import com.pulsefit.subscription.entity.MembershipPlan;
import com.pulsefit.subscription.entity.Subscription;
import com.pulsefit.subscription.repository.MembershipPlanRepository;
import com.pulsefit.subscription.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private MembershipPlanRepository planRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Override
    public void run(String... args) {
        if (planRepository.count() == 0) {
            MembershipPlan p1 = new MembershipPlan(
                    "PLAN-BRONZE",
                    "Bronze Single-Club Access",
                    "Access to your designated home gym only.",
                    39.99,
                    30,
                    "SINGLE_CENTER",
                    "FAC-DOWNTOWN"
            );

            MembershipPlan p2 = new MembershipPlan(
                    "PLAN-SILVER",
                    "Silver Dual-Club Access",
                    "Access to Downtown and Uptown facilities.",
                    69.99,
                    60,
                    "MULTI_CENTER_REGIONAL",
                    "FAC-DOWNTOWN,FAC-UPTOWN"
            );

            MembershipPlan p3 = new MembershipPlan(
                    "PLAN-GOLD",
                    "Gold All-Access Multi-Facility Pass",
                    "Unlimited nationwide access to all PulseFit health club facilities.",
                    99.99,
                    90,
                    "ALL_ACCESS_NATIONAL",
                    "*"
            );

            planRepository.save(p1);
            planRepository.save(p2);
            planRepository.save(p3);

            // Pre-seed an active Gold subscription for John Doe (PF-1001)
            subscriptionRepository.save(new Subscription(
                    1L,
                    "PF-1001",
                    p3.getId(),
                    p3.getName(),
                    p3.getTier(),
                    p3.getAllowedFacilityIds(),
                    LocalDate.now().minusDays(10),
                    LocalDate.now().plusDays(80),
                    true
            ));

            // Pre-seed an active Bronze subscription for Jane Smith (PF-1002) - Downtown only
            subscriptionRepository.save(new Subscription(
                    2L,
                    "PF-1002",
                    p1.getId(),
                    p1.getName(),
                    p1.getTier(),
                    p1.getAllowedFacilityIds(),
                    LocalDate.now().minusDays(5),
                    LocalDate.now().plusDays(25),
                    false
            ));
        }
    }
}
