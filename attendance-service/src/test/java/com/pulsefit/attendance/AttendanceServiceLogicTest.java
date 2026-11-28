package com.pulsefit.attendance;

import com.pulsefit.attendance.client.MemberClient;
import com.pulsefit.attendance.client.SubscriptionClient;
import com.pulsefit.attendance.dto.ActiveSubscriptionDto;
import com.pulsefit.attendance.dto.CheckInRequest;
import com.pulsefit.attendance.dto.CheckInResponse;
import com.pulsefit.attendance.dto.MemberDto;
import com.pulsefit.attendance.entity.AttendanceRecord;
import com.pulsefit.attendance.repository.AttendanceRepository;
import com.pulsefit.attendance.service.AttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceLogicTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private MemberClient memberClient;

    @Mock
    private SubscriptionClient subscriptionClient;

    @InjectMocks
    private AttendanceService attendanceService;

    private MemberDto activeMember;
    private ActiveSubscriptionDto goldSubscription;

    @BeforeEach
    void setUp() {
        activeMember = new MemberDto();
        activeMember.setId(1L);
        activeMember.setMemberCode("PF-1001");
        activeMember.setFullName("John Doe");
        activeMember.setStatus("ACTIVE");
        activeMember.setMedicalClearance(true);
        activeMember.setHomeFacilityId("FAC-DOWNTOWN");

        goldSubscription = new ActiveSubscriptionDto();
        goldSubscription.setActive(true);
        goldSubscription.setSubscriptionId(101L);
        goldSubscription.setMemberCode("PF-1001");
        goldSubscription.setPlanName("Gold All-Access Multi-Facility Pass");
        goldSubscription.setAllowedFacilityIds("*");
        goldSubscription.setStartDate(LocalDate.now().minusDays(5));
        goldSubscription.setEndDate(LocalDate.now().plusDays(25));
        goldSubscription.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("Turnstile Access GRANTED for member with active All-Access plan")
    void testCheckIn_AccessGranted() {
        when(memberClient.getMemberByCode("PF-1001")).thenReturn(activeMember);
        when(subscriptionClient.getActiveSubscriptionForMemberCode("PF-1001")).thenReturn(goldSubscription);
        when(attendanceRepository.save(any(AttendanceRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckInRequest request = new CheckInRequest("PF-1001", "FAC-UPTOWN", "TURNSTILE-01");
        CheckInResponse response = attendanceService.processCheckIn(request);

        assertTrue(response.isAccessGranted());
        assertEquals("GRANTED", response.getStatus());
        assertEquals("PF-1001", response.getMemberCode());
        assertEquals("FAC-UPTOWN", response.getFacilityId());
        verify(attendanceRepository, times(1)).save(any(AttendanceRecord.class));
    }

    @Test
    @DisplayName("Turnstile Access DENIED if plan does not include requested facility")
    void testCheckIn_AccessDenied_FacilityNotPermitted() {
        ActiveSubscriptionDto bronzeSingleClub = new ActiveSubscriptionDto();
        bronzeSingleClub.setActive(true);
        bronzeSingleClub.setPlanName("Bronze Single-Club");
        bronzeSingleClub.setAllowedFacilityIds("FAC-DOWNTOWN"); // Only downtown allowed

        when(memberClient.getMemberByCode("PF-1001")).thenReturn(activeMember);
        when(subscriptionClient.getActiveSubscriptionForMemberCode("PF-1001")).thenReturn(bronzeSingleClub);
        when(attendanceRepository.save(any(AttendanceRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckInRequest request = new CheckInRequest("PF-1001", "FAC-UPTOWN", "TURNSTILE-01");
        CheckInResponse response = attendanceService.processCheckIn(request);

        assertFalse(response.isAccessGranted());
        assertEquals("DENIED", response.getStatus());
        assertTrue(response.getReason().contains("does not permit entry"));
    }

    @Test
    @DisplayName("Turnstile Access DENIED if member has no active subscription")
    void testCheckIn_AccessDenied_NoActiveSubscription() {
        when(memberClient.getMemberByCode("PF-1001")).thenReturn(activeMember);
        when(subscriptionClient.getActiveSubscriptionForMemberCode("PF-1001")).thenReturn(ActiveSubscriptionDto.inactive(1L, "PF-1001", "EXPIRED"));
        when(attendanceRepository.save(any(AttendanceRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckInRequest request = new CheckInRequest("PF-1001", "FAC-DOWNTOWN", "TURNSTILE-01");
        CheckInResponse response = attendanceService.processCheckIn(request);

        assertFalse(response.isAccessGranted());
        assertEquals("DENIED", response.getStatus());
        assertTrue(response.getReason().contains("No active subscription"));
    }

    @Test
    @DisplayName("Turnstile Access DENIED if medical clearance is missing")
    void testCheckIn_AccessDenied_NoMedicalClearance() {
        activeMember.setMedicalClearance(false);
        when(memberClient.getMemberByCode("PF-1001")).thenReturn(activeMember);
        when(attendanceRepository.save(any(AttendanceRecord.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckInRequest request = new CheckInRequest("PF-1001", "FAC-DOWNTOWN", "TURNSTILE-01");
        CheckInResponse response = attendanceService.processCheckIn(request);

        assertFalse(response.isAccessGranted());
        assertEquals("DENIED", response.getStatus());
        assertTrue(response.getReason().contains("Medical clearance is required"));
    }
}
