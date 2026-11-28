package com.pulsefit.subscription.dto;

import java.time.LocalDate;

public class ActiveSubscriptionDto {
    private boolean active;
    private Long subscriptionId;
    private Long memberId;
    private String memberCode;
    private String planName;
    private String planTier;
    private String allowedFacilityIds;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    public ActiveSubscriptionDto() {}

    public ActiveSubscriptionDto(boolean active, Long subscriptionId, Long memberId, String memberCode, String planName, String planTier, String allowedFacilityIds, LocalDate startDate, LocalDate endDate, String status) {
        this.active = active;
        this.subscriptionId = subscriptionId;
        this.memberId = memberId;
        this.memberCode = memberCode;
        this.planName = planName;
        this.planTier = planTier;
        this.allowedFacilityIds = allowedFacilityIds;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public static ActiveSubscriptionDto inactive(Long memberId, String memberCode, String reason) {
        ActiveSubscriptionDto dto = new ActiveSubscriptionDto();
        dto.setActive(false);
        dto.setMemberId(memberId);
        dto.setMemberCode(memberCode);
        dto.setStatus(reason);
        return dto;
    }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Long getSubscriptionId() { return subscriptionId; }
    public void setSubscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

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
}
