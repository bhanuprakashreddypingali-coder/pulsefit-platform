package com.pulsefit.member.repository;

import com.pulsefit.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByMemberCode(String memberCode);
    Optional<Member> findByEmail(String email);
    List<Member> findByHomeFacilityId(String homeFacilityId);
    boolean existsByMemberCode(String memberCode);
    boolean existsByEmail(String email);
}
