package com.pulsefit.subscription.repository;

import com.pulsefit.subscription.entity.MembershipPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
    Optional<MembershipPlan> findByPlanCode(String planCode);
    boolean existsByPlanCode(String planCode);
}
