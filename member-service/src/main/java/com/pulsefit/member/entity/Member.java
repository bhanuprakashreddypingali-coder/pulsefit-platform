package com.pulsefit.member.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String memberCode; // e.g., PF-1001

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    private String phone;

    private String homeFacilityId; // e.g. FAC-DOWNTOWN

    private boolean medicalClearance = true;

    private String status = "ACTIVE"; // ACTIVE, INACTIVE, SUSPENDED

    private String emergencyContactName;
    private String emergencyContactPhone;

    private LocalDate joinedDate;

    public Member() {
        this.joinedDate = LocalDate.now();
    }

    public Member(String memberCode, String fullName, String email, String phone, String homeFacilityId, boolean medicalClearance, String status) {
        this.memberCode = memberCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.homeFacilityId = homeFacilityId;
        this.medicalClearance = medicalClearance;
        this.status = status;
        this.joinedDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getHomeFacilityId() { return homeFacilityId; }
    public void setHomeFacilityId(String homeFacilityId) { this.homeFacilityId = homeFacilityId; }

    public boolean isMedicalClearance() { return medicalClearance; }
    public void setMedicalClearance(boolean medicalClearance) { this.medicalClearance = medicalClearance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }

    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public void setEmergencyContactPhone(String emergencyContactPhone) { this.emergencyContactPhone = emergencyContactPhone; }

    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }
}
