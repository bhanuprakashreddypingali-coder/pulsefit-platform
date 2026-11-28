package com.pulsefit.attendance.dto;

public class CheckOutRequest {
    private String memberCode;
    private String facilityId;

    public CheckOutRequest() {}

    public CheckOutRequest(String memberCode, String facilityId) {
        this.memberCode = memberCode;
        this.facilityId = facilityId;
    }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }
}
