package com.pulsefit.subscription;

import com.pulsefit.subscription.client.MemberClient;
import com.pulsefit.subscription.dto.ActiveSubscriptionDto;
import com.pulsefit.subscription.dto.AssignPlanRequest;
import com.pulsefit.subscription.dto.MemberDto;
import com.pulsefit.subscription.entity.MembershipPlan;
import com.pulsefit.subscription.entity.Subscription;
import com.pulsefit.subscription.repository.MembershipPlanRepository;
import com.pulsefit.subscription.repository.SubscriptionRepository;
import com.pulsefit.subscription.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceLogicTest {

    @Mock
    private MembershipPlanRepository planRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private MemberClient memberClient;

    @InjectMocks
    private SubscriptionService subscriptionService;

    private MembershipPlan plan;
    private MemberDto activeMember;

    @BeforeEach
    void setUp() {
        plan = new MembershipPlan("PLAN-GOLD", "Gold All-Access", "All facilities", 99.99, 90, "ALL_ACCESS_NATIONAL", "*");
        plan.setId(10L);

        activeMember = new MemberDto();
        activeMember.setId(1L);
        activeMember.setMemberCode("PF-1001");
        activeMember.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("Assign plan queries member client and creates subscription")
    void testAssignPlan_Success() {
        when(memberClient.getMemberById(1L)).thenReturn(activeMember);
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(i -> i.getArgument(0));

        AssignPlanRequest req = new AssignPlanRequest(1L, 10L, true);
        Subscription sub = subscriptionService.assignPlan(req);

        assertNotNull(sub);
        assertEquals("PF-1001", sub.getMemberCode());
        assertEquals("Gold All-Access", sub.getPlanName());
        assertEquals("ACTIVE", sub.getStatus());
        assertEquals(LocalDate.now().plusDays(90), sub.getEndDate());
        verify(memberClient, times(1)).getMemberById(1L);
    }

    @Test
    @DisplayName("Renew subscription extends end date by plan duration and increments renewal count")
    void testRenewSubscription_Success() {
        Subscription existing = new Subscription(1L, "PF-1001", 10L, "Gold All-Access", "ALL_ACCESS_NATIONAL", "*",
                LocalDate.now().minusDays(30), LocalDate.now().plusDays(10), true);
        existing.setId(50L);

        when(subscriptionRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planRepository.findById(10L)).thenReturn(Optional.of(plan));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(i -> i.getArgument(0));

        Subscription renewed = subscriptionService.renewSubscription(50L);

        assertNotNull(renewed);
        assertEquals(1, renewed.getRenewalCount());
        assertEquals(LocalDate.now().plusDays(100), renewed.getEndDate());
    }

    @Test
    @DisplayName("Get active subscription for member returns active DTO")
    void testGetActiveSubscriptionForMember_Found() {
        Subscription existing = new Subscription(1L, "PF-1001", 10L, "Gold All-Access", "ALL_ACCESS_NATIONAL", "*",
                LocalDate.now().minusDays(5), LocalDate.now().plusDays(25), true);
        existing.setId(50L);

        when(subscriptionRepository.findActiveSubscriptionsByMemberId(eq(1L), any(LocalDate.class)))
                .thenReturn(List.of(existing));

        ActiveSubscriptionDto activeDto = subscriptionService.getActiveSubscriptionForMember(1L);

        assertTrue(activeDto.isActive());
        assertEquals("PF-1001", activeDto.getMemberCode());
        assertEquals("Gold All-Access", activeDto.getPlanName());
    }
}
