package com.pulsefit.attendance.controller;

import com.pulsefit.attendance.dto.CheckInRequest;
import com.pulsefit.attendance.dto.CheckInResponse;
import com.pulsefit.attendance.dto.CheckOutRequest;
import com.pulsefit.attendance.dto.FacilityAnalyticsDto;
import com.pulsefit.attendance.entity.AttendanceRecord;
import com.pulsefit.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/check-in")
    public ResponseEntity<CheckInResponse> checkIn(@RequestBody CheckInRequest request) {
        CheckInResponse response = attendanceService.processCheckIn(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/check-out")
    public ResponseEntity<?> checkOut(@RequestBody CheckOutRequest request) {
        Map<String, Object> result = attendanceService.processCheckOut(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/history/{memberCode}")
    public ResponseEntity<List<AttendanceRecord>> getHistoryByMember(@PathVariable String memberCode) {
        return ResponseEntity.ok(attendanceService.getHistoryByMember(memberCode));
    }

    @GetMapping("/facility/{facilityId}")
    public ResponseEntity<List<AttendanceRecord>> getRecordsByFacility(@PathVariable String facilityId) {
        return ResponseEntity.ok(attendanceService.getRecordsByFacility(facilityId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<AttendanceRecord>> getAllRecords() {
        return ResponseEntity.ok(attendanceService.getAllRecords());
    }

    @GetMapping("/analytics/facility/{facilityId}")
    public ResponseEntity<FacilityAnalyticsDto> getFacilityAnalytics(@PathVariable String facilityId) {
        return ResponseEntity.ok(attendanceService.getFacilityAnalytics(facilityId));
    }
}
