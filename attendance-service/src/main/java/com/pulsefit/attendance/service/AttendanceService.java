package com.pulsefit.attendance.service;

import com.pulsefit.attendance.client.MemberClient;
import com.pulsefit.attendance.client.SubscriptionClient;
import com.pulsefit.attendance.dto.ActiveSubscriptionDto;
import com.pulsefit.attendance.dto.CheckInRequest;
import com.pulsefit.attendance.dto.CheckInResponse;
import com.pulsefit.attendance.dto.CheckOutRequest;
import com.pulsefit.attendance.dto.FacilityAnalyticsDto;
import com.pulsefit.attendance.dto.MemberDto;
import com.pulsefit.attendance.entity.AttendanceRecord;
import com.pulsefit.attendance.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private MemberClient memberClient;

    @Autowired
    private SubscriptionClient subscriptionClient;

    public CheckInResponse processCheckIn(CheckInRequest request) {
        String memberCode = request.getMemberCode();
        String facilityId = request.getFacilityId();
        String turnstileId = request.getTurnstileId() != null ? request.getTurnstileId() : "TURNSTILE-01";

        // Step 1: Inter-service communication -> Query Member Service
        MemberDto member;
        try {
            member = memberClient.getMemberByCode(memberCode);
        } catch (Exception e) {
            AttendanceRecord record = new AttendanceRecord(memberCode, "Unknown", facilityId, turnstileId, "DENIED", "MEMBER_SERVICE_UNAVAILABLE", "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Unable to verify member details with Member Service: " + e.getMessage(), memberCode, "Unknown", facilityId, turnstileId, "N/A", record.getId());
        }

        if (member == null) {
            AttendanceRecord record = new AttendanceRecord(memberCode, "Unknown", facilityId, turnstileId, "DENIED", "MEMBER_NOT_FOUND", "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Member record not found in system", memberCode, "Unknown", facilityId, turnstileId, "N/A", record.getId());
        }

        if (!"ACTIVE".equalsIgnoreCase(member.getStatus())) {
            AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "DENIED", "MEMBER_STATUS_" + member.getStatus(), "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Member account is " + member.getStatus(), memberCode, member.getFullName(), facilityId, turnstileId, "N/A", record.getId());
        }

        if (!member.isMedicalClearance()) {
            AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "DENIED", "MEDICAL_CLEARANCE_REQUIRED", "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Medical clearance is required prior to facility workout", memberCode, member.getFullName(), facilityId, turnstileId, "N/A", record.getId());
        }

        // Step 2: Inter-service communication -> Query Subscription Service
        ActiveSubscriptionDto subscription;
        try {
            subscription = subscriptionClient.getActiveSubscriptionForMemberCode(memberCode);
        } catch (Exception e) {
            AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "DENIED", "SUBSCRIPTION_SERVICE_UNAVAILABLE", "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Unable to verify subscription with Subscription Service: " + e.getMessage(), memberCode, member.getFullName(), facilityId, turnstileId, "N/A", record.getId());
        }

        if (subscription == null || !subscription.isActive()) {
            AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "DENIED", "NO_ACTIVE_SUBSCRIPTION", "N/A");
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "No active subscription found. Please renew membership plan.", memberCode, member.getFullName(), facilityId, turnstileId, "N/A", record.getId());
        }

        // Step 3: Check Facility Permissions
        String allowedFacilities = subscription.getAllowedFacilityIds();
        boolean isAllowed = false;
        if ("*".equals(allowedFacilities)) {
            isAllowed = true;
        } else if (allowedFacilities != null) {
            for (String allowed : allowedFacilities.split(",")) {
                if (allowed.trim().equalsIgnoreCase(facilityId)) {
                    isAllowed = true;
                    break;
                }
            }
        }

        if (!isAllowed) {
            AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "DENIED", "FACILITY_ACCESS_NOT_INCLUDED_IN_PLAN", subscription.getPlanName());
            attendanceRepository.save(record);
            return new CheckInResponse(false, "DENIED", "Plan (" + subscription.getPlanName() + ") does not permit entry to " + facilityId + ". Permitted: " + allowedFacilities, memberCode, member.getFullName(), facilityId, turnstileId, subscription.getPlanName(), record.getId());
        }

        // Step 4: Access Granted -> Log & unlock turnstile
        AttendanceRecord record = new AttendanceRecord(memberCode, member.getFullName(), facilityId, turnstileId, "GRANTED", "ACCESS_GRANTED_VALID_SUBSCRIPTION", subscription.getPlanName());
        attendanceRepository.save(record);
        return new CheckInResponse(true, "GRANTED", "Access granted. Welcome to PulseFit " + facilityId + "!", memberCode, member.getFullName(), facilityId, turnstileId, subscription.getPlanName(), record.getId());
    }

    public Map<String, Object> processCheckOut(CheckOutRequest request) {
        Optional<AttendanceRecord> openVisit = attendanceRepository
                .findFirstByMemberCodeAndFacilityIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(request.getMemberCode(), request.getFacilityId());

        if (openVisit.isPresent()) {
            AttendanceRecord record = openVisit.get();
            record.setCheckOutTime(LocalDateTime.now());
            attendanceRepository.save(record);
            return Map.of("success", true, "message", "Check-out logged successfully", "memberCode", request.getMemberCode(), "checkOutTime", record.getCheckOutTime());
        } else {
            return Map.of("success", false, "message", "No active open check-in session found for this member at " + request.getFacilityId());
        }
    }

    public List<AttendanceRecord> getHistoryByMember(String memberCode) {
        return attendanceRepository.findByMemberCodeOrderByCheckInTimeDesc(memberCode);
    }

    public List<AttendanceRecord> getRecordsByFacility(String facilityId) {
        return attendanceRepository.findByFacilityIdOrderByCheckInTimeDesc(facilityId);
    }

    public List<AttendanceRecord> getAllRecords() {
        return attendanceRepository.findAllByOrderByCheckInTimeDesc();
    }

    public FacilityAnalyticsDto getFacilityAnalytics(String facilityId) {
        List<AttendanceRecord> records = attendanceRepository.findByFacilityIdOrderByCheckInTimeDesc(facilityId);

        long totalAttempts = records.size();
        long granted = 0;
        long denied = 0;
        long activeNow = 0;
        Map<String, Long> denialReasons = new HashMap<>();

        for (AttendanceRecord r : records) {
            if ("GRANTED".equalsIgnoreCase(r.getStatus())) {
                granted++;
                if (r.getCheckOutTime() == null && r.getCheckInTime().isAfter(LocalDateTime.now().minusHours(4))) {
                    activeNow++;
                }
            } else {
                denied++;
                String reason = r.getAccessResultReason() != null ? r.getAccessResultReason() : "OTHER";
                denialReasons.put(reason, denialReasons.getOrDefault(reason, 0L) + 1);
            }
        }

        double approvalRate = totalAttempts > 0 ? ((double) granted / totalAttempts) * 100.0 : 0.0;
        approvalRate = Math.round(approvalRate * 100.0) / 100.0;

        return new FacilityAnalyticsDto(facilityId, totalAttempts, granted, denied, activeNow, approvalRate, denialReasons);
    }
}
