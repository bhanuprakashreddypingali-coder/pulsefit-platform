package com.pulsefit.attendance.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_records")
public class AttendanceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String memberCode;

    private String memberName;

    @Column(nullable = false)
    private String facilityId; // e.g., FAC-DOWNTOWN

    private String turnstileId; // e.g., TURNSTILE-01

    @Column(nullable = false)
    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    @Column(nullable = false)
    private String status; // GRANTED, DENIED

    private String accessResultReason; // VALID_SUBSCRIPTION, EXPIRED_SUBSCRIPTION, FACILITY_NOT_PERMITTED, etc.

    private String planName;

    public AttendanceRecord() {
        this.checkInTime = LocalDateTime.now();
    }

    public AttendanceRecord(String memberCode, String memberName, String facilityId, String turnstileId, String status, String accessResultReason, String planName) {
        this.memberCode = memberCode;
        this.memberName = memberName;
        this.facilityId = facilityId;
        this.turnstileId = turnstileId;
        this.checkInTime = LocalDateTime.now();
        this.status = status;
        this.accessResultReason = accessResultReason;
        this.planName = planName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }

    public String getTurnstileId() { return turnstileId; }
    public void setTurnstileId(String turnstileId) { this.turnstileId = turnstileId; }

    public LocalDateTime getCheckInTime() { return checkInTime; }
    public void setCheckInTime(LocalDateTime checkInTime) { this.checkInTime = checkInTime; }

    public LocalDateTime getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(LocalDateTime checkOutTime) { this.checkOutTime = checkOutTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAccessResultReason() { return accessResultReason; }
    public void setAccessResultReason(String accessResultReason) { this.accessResultReason = accessResultReason; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
}
