package com.pulsefit.subscription.repository;

import com.pulsefit.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByMemberId(Long memberId);
    List<Subscription> findByMemberCode(String memberCode);

    @Query("SELECT s FROM Subscription s WHERE s.memberId = :memberId AND s.status = 'ACTIVE' AND s.endDate >= :today ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptionsByMemberId(@Param("memberId") Long memberId, @Param("today") LocalDate today);

    @Query("SELECT s FROM Subscription s WHERE s.memberCode = :memberCode AND s.status = 'ACTIVE' AND s.endDate >= :today ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptionsByMemberCode(@Param("memberCode") String memberCode, @Param("today") LocalDate today);

    List<Subscription> findByStatusAndEndDateBefore(String status, LocalDate date);
}
