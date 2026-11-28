package com.pulsefit.attendance.dto;

public class CheckInRequest {
    private String memberCode;
    private String facilityId; // e.g., FAC-DOWNTOWN
    private String turnstileId; // e.g., TURNSTILE-01

    public CheckInRequest() {}

    public CheckInRequest(String memberCode, String facilityId, String turnstileId) {
        this.memberCode = memberCode;
        this.facilityId = facilityId;
        this.turnstileId = turnstileId;
    }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }

    public String getTurnstileId() { return turnstileId; }
    public void setTurnstileId(String turnstileId) { this.turnstileId = turnstileId; }
}
