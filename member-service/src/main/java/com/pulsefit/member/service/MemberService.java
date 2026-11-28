package com.pulsefit.member.service;

import com.pulsefit.member.entity.Member;
import com.pulsefit.member.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MemberService {

    @Autowired
    private MemberRepository memberRepository;

    public Member createMember(Member member) {
        if (member.getMemberCode() == null || member.getMemberCode().isBlank()) {
            member.setMemberCode("PF-" + (1000 + memberRepository.count() + 1));
        }
        if (memberRepository.existsByMemberCode(member.getMemberCode())) {
            throw new IllegalArgumentException("Member code already exists: " + member.getMemberCode());
        }
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + member.getEmail());
        }
        return memberRepository.save(member);
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public Optional<Member> getMemberById(Long id) {
        return memberRepository.findById(id);
    }

    public Optional<Member> getMemberByCode(String memberCode) {
        return memberRepository.findByMemberCode(memberCode);
    }

    public List<Member> getMembersByFacility(String facilityId) {
        return memberRepository.findByHomeFacilityId(facilityId);
    }

    public Member updateMember(Long id, Member updated) {
        Member existing = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + id));

        if (updated.getFullName() != null) existing.setFullName(updated.getFullName());
        if (updated.getPhone() != null) existing.setPhone(updated.getPhone());
        if (updated.getHomeFacilityId() != null) existing.setHomeFacilityId(updated.getHomeFacilityId());
        existing.setMedicalClearance(updated.isMedicalClearance());
        if (updated.getStatus() != null) existing.setStatus(updated.getStatus());
        if (updated.getEmergencyContactName() != null) existing.setEmergencyContactName(updated.getEmergencyContactName());
        if (updated.getEmergencyContactPhone() != null) existing.setEmergencyContactPhone(updated.getEmergencyContactPhone());

        return memberRepository.save(existing);
    }

    public void deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new IllegalArgumentException("Member not found with id: " + id);
        }
        memberRepository.deleteById(id);
    }
}
