package com.pulsefit.member;

import com.pulsefit.member.entity.Member;
import com.pulsefit.member.repository.MemberRepository;
import com.pulsefit.member.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceLogicTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member("PF-1001", "John Doe", "john@example.com", "+1-555-0101", "FAC-DOWNTOWN", true, "ACTIVE");
        member.setId(1L);
    }

    @Test
    @DisplayName("Create member generates code if absent and saves")
    void testCreateMember_Success() {
        Member newMember = new Member(null, "Alice Smith", "alice@example.com", "+1-555-0909", "FAC-UPTOWN", true, "ACTIVE");
        when(memberRepository.count()).thenReturn(1L);
        when(memberRepository.existsByMemberCode(any())).thenReturn(false);
        when(memberRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(i -> i.getArgument(0));

        Member created = memberService.createMember(newMember);

        assertNotNull(created);
        assertEquals("PF-1002", created.getMemberCode());
        assertEquals("Alice Smith", created.getFullName());
        verify(memberRepository, times(1)).save(any(Member.class));
    }

    @Test
    @DisplayName("Create member throws exception if email is duplicated")
    void testCreateMember_DuplicateEmail() {
        when(memberRepository.existsByMemberCode("PF-1001")).thenReturn(false);
        when(memberRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> memberService.createMember(member));
    }

    @Test
    @DisplayName("Get member by member code returns member")
    void testGetMemberByCode() {
        when(memberRepository.findByMemberCode("PF-1001")).thenReturn(Optional.of(member));

        Optional<Member> found = memberService.getMemberByCode("PF-1001");
        assertTrue(found.isPresent());
        assertEquals("John Doe", found.get().getFullName());
    }
}
