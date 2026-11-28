package com.pulsefit.attendance.dto;

import java.time.LocalDateTime;

public class CheckInResponse {
    private boolean accessGranted;
    private String status; // GRANTED or DENIED
    private String reason;
    private String memberCode;
    private String memberName;
    private String facilityId;
    private String turnstileId;
    private String planName;
    private LocalDateTime timestamp;
    private Long attendanceRecordId;

    public CheckInResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public CheckInResponse(boolean accessGranted, String status, String reason, String memberCode, String memberName, String facilityId, String turnstileId, String planName, Long attendanceRecordId) {
        this.accessGranted = accessGranted;
        this.status = status;
        this.reason = reason;
        this.memberCode = memberCode;
        this.memberName = memberName;
        this.facilityId = facilityId;
        this.turnstileId = turnstileId;
        this.planName = planName;
        this.timestamp = LocalDateTime.now();
        this.attendanceRecordId = attendanceRecordId;
    }

    public boolean isAccessGranted() { return accessGranted; }
    public void setAccessGranted(boolean accessGranted) { this.accessGranted = accessGranted; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getMemberCode() { return memberCode; }
    public void setMemberCode(String memberCode) { this.memberCode = memberCode; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getFacilityId() { return facilityId; }
    public void setFacilityId(String facilityId) { this.facilityId = facilityId; }

    public String getTurnstileId() { return turnstileId; }
    public void setTurnstileId(String turnstileId) { this.turnstileId = turnstileId; }

    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Long getAttendanceRecordId() { return attendanceRecordId; }
    public void setAttendanceRecordId(Long attendanceRecordId) { this.attendanceRecordId = attendanceRecordId; }
}
