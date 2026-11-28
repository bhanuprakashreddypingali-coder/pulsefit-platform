package com.pulsefit.subscription.dto;

public class MemberDto {
    private Long id;
    private String memberCode;
    private String fullName;
    private String email;
    private String homeFacilityId;
    private boolean medicalClearance;
    private String status;

    public MemberDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHomeFacilityId() { return homeFacilityId; }
    public void setHomeFacilityId(String homeFacilityId) { this.homeFacilityId = homeFacilityId; }

    public boolean isMedicalClearance() { return medicalClearance; }
    public void setMedicalClearance(boolean medicalClearance) { this.medicalClearance = medicalClearance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
