package com.pulsefit.subscription.dto;

public class AssignPlanRequest {
    private Long memberId;
    private Long planId;
    private boolean autoRenew = true;

    public AssignPlanRequest() {}

    public AssignPlanRequest(Long memberId, Long planId, boolean autoRenew) {
        this.memberId = memberId;
        this.planId = planId;
        this.autoRenew = autoRenew;
    }

    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }

    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }

    public boolean isAutoRenew() { return autoRenew; }
    public void setAutoRenew(boolean autoRenew) { this.autoRenew = autoRenew; }
}
