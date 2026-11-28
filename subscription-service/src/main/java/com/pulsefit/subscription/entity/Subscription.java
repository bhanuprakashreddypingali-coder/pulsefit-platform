package com.pulsefit.subscription.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long memberId;

    @Column(nullable = false)
    private String memberCode;

    @Column(nullable = false)
    private Long planId;

    private String planName;

    private String planTier;

    private String allowedFacilityIds;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, EXPIRED, PENDING_RENEWAL, CANCELLED

    private boolean autoRenew = true;

    private int renewalCount = 0;

    public Subscription() {}

    public Subscription(Long memberId, String memberCode, Long planId, String planName, String planTier, String allowedFacilityIds, LocalDate startDate, LocalDate endDate, boolean autoRenew) {
        this.memberId = memberId;
        this.memberCode = memberCode;
        this.planId = planId;
        this.planName = planName;
        this.planTier = planTier;
        this.allowedFacilityIds = allowedFacilityIds;
        this.startDate = startDate;
        this.endDate = endDate;
        this.autoRenew = autoRenew;
        this.status = "ACTIVE";
        this.renewalCount = 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public String getPlanTier() { return planTier; }
    public void setPlanTier(String planTier) { this.planTier = planTier; }

    public String getAllowedFacilityIds() { return allowedFacilityIds; }
    public void setAllowedFacilityIds(String allowedFacilityIds) { this.allowedFacilityIds = allowedFacilityIds; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isAutoRenew() { return autoRenew; }
    public void setAutoRenew(boolean autoRenew) { this.autoRenew = autoRenew; }

    public int getRenewalCount() { return renewalCount; }
    public void setRenewalCount(int renewalCount) { this.renewalCount = renewalCount; }
}
