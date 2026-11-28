package com.pulsefit.attendance.repository;

import com.pulsefit.attendance.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByMemberCodeOrderByCheckInTimeDesc(String memberCode);

    List<AttendanceRecord> findByFacilityIdOrderByCheckInTimeDesc(String facilityId);

    List<AttendanceRecord> findAllByOrderByCheckInTimeDesc();

    Optional<AttendanceRecord> findFirstByMemberCodeAndFacilityIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(String memberCode, String facilityId);

    long countByFacilityIdAndStatus(String facilityId, String status);

    long countByFacilityIdAndCheckInTimeAfter(String facilityId, LocalDateTime time);
}
