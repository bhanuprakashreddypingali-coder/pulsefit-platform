package com.pulsefit.attendance.dto;

import java.util.Map;

public class FacilityAnalyticsDto {
    private String facilityId;
    private long totalCheckInAttempts;
    private long grantedVisits;
    private long deniedVisits;
    private long activeWorkoutMembersNow;
    private double accessApprovalRate;
    private Map<String, Long> denialReasonBreakdown;

    public FacilityAnalyticsDto() {}

    public FacilityAnalyticsDto(String facilityId, long totalCheckInAttempts, long grantedVisits, long deniedVisits, long activeWorkoutMembersNow, double accessApprovalRate, Map<String, Long> denialReasonBreakdown) {
        this.facilityId = facilityId;
        this.totalCheckInAttempts = totalCheckInAttempts;
        this.grantedVisits = grantedVisits;
        this.deniedVisits = deniedVisits;
        this.activeWorkoutMembersNow = activeWorkoutMembersNow;
        this.accessApprovalRate = accessApprovalRate;
        this.denialReasonBreakdown = denialReasonBreakdown;
    }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }

    public long getTotalCheckInAttempts() { return totalCheckInAttempts; }
    public void setTotalCheckInAttempts(long totalCheckInAttempts) { this.totalCheckInAttempts = totalCheckInAttempts; }

    public long getGrantedVisits() { return grantedVisits; }
    public void setGrantedVisits(long grantedVisits) { this.grantedVisits = grantedVisits; }

    public long getDeniedVisits() { return deniedVisits; }
    public void setDeniedVisits(long deniedVisits) { this.deniedVisits = deniedVisits; }

    public long getActiveWorkoutMembersNow() { return activeWorkoutMembersNow; }
    public void setActiveWorkoutMembersNow(long activeWorkoutMembersNow) { this.activeWorkoutMembersNow = activeWorkoutMembersNow; }

    public double getAccessApprovalRate() { return accessApprovalRate; }
    public void setAccessApprovalRate(double accessApprovalRate) { this.accessApprovalRate = accessApprovalRate; }

    public Map<String, Long> getDenialReasonBreakdown() { return denialReasonBreakdown; }
    public void setDenialReasonBreakdown(Map<String, Long> denialReasonBreakdown) { this.denialReasonBreakdown = denialReasonBreakdown; }
}
