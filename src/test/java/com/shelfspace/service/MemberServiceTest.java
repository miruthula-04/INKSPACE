package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.LoanDao;
import com.shelfspace.dao.MemberDao;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private MemberService memberService;
    private MockMemberDao mockMemberDao;

    @BeforeEach
    void setUp() {
        mockMemberDao = new MockMemberDao();
        memberService = new MemberService(mockMemberDao, new MockLoanDao(), new MockAuditDao());
    }

    @Test
    @DisplayName("Should validate required member fields")
    void shouldValidateRequiredFields() {
        Member invalid = new Member();
        invalid.setFullName("");
        assertThatThrownBy(() -> memberService.saveMember(invalid, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should validate email format during registration")
    void shouldValidateEmailFormat() {
        Member m = new Member(0, "MEM-99", "John Doe", "invalid-email", "555-1234", "CS", "STU-1", MemberStatus.ACTIVE);
        assertThatThrownBy(() -> memberService.saveMember(m, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("valid email address");
    }

    @Test
    @DisplayName("Should change member status")
    void shouldUpdateMemberStatus() {
        mockMemberDao.member = new Member(10, "MEM-10", "Alice Smith", "alice@oakridge.edu", "555-2233", "Math", "STU-2", MemberStatus.ACTIVE);
        boolean changed = memberService.setMemberStatus(10, MemberStatus.INACTIVE, 1);
        assertThat(changed).isTrue();
        assertThat(mockMemberDao.updatedStatus).isEqualTo(MemberStatus.INACTIVE);
    }

    private static class MockMemberDao implements MemberDao {
        Member member;
        MemberStatus updatedStatus;

        @Override public java.util.List<Member> findAll(String q, MemberStatus s) { return java.util.List.of(member); }
        @Override public Optional<Member> findById(int id) { return Optional.ofNullable(member); }
        @Override public Optional<Member> findByCode(String c) { return Optional.empty(); }
        @Override public Optional<Member> findByEmail(String e) { return Optional.empty(); }
        @Override public Optional<Member> findByIdentifier(String i) { return Optional.empty(); }
        @Override public int insert(Member m) { return 10; }
        @Override public boolean update(Member m) { return true; }
        @Override public boolean updateStatus(int id, MemberStatus s) { this.updatedStatus = s; return true; }
        @Override public int getActiveLoanCount(int id) { return 0; }
        @Override public boolean hasHistoricalLoans(int id) { return false; }
        @Override public int countTotalMembers() { return 1; }
        @Override public int countActiveMembers() { return 1; }
    }

    private static class MockLoanDao implements LoanDao {
        @Override public Optional<com.shelfspace.model.Loan> findById(int id) { return Optional.empty(); }
        @Override public java.util.List<com.shelfspace.model.Loan> findAll(String q, com.shelfspace.model.LoanStatus s, Integer m, Integer b, java.time.LocalDate st, java.time.LocalDate e) { return java.util.List.of(); }
        @Override public java.util.List<com.shelfspace.model.Loan> findActiveLoansByMember(int m) { return java.util.List.of(); }
        @Override public java.util.List<com.shelfspace.model.Loan> findOverdueLoans() { return java.util.List.of(); }
        @Override public int insert(java.sql.Connection c, com.shelfspace.model.Loan l) { return 1; }
        @Override public boolean updateReturn(java.sql.Connection c, int id, java.time.LocalDate r, java.math.BigDecimal f, Integer u, boolean w, String wr) { return true; }
        @Override public boolean updateStatus(java.sql.Connection c, int id, com.shelfspace.model.LoanStatus s) { return true; }
        @Override public Optional<com.shelfspace.model.Loan> lockLoanForUpdate(java.sql.Connection c, int id) { return Optional.empty(); }
        @Override public int countActiveLoans() { return 0; }
        @Override public int countOverdueLoans() { return 0; }
        @Override public java.math.BigDecimal sumOutstandingFines() { return java.math.BigDecimal.ZERO; }
        @Override public java.math.BigDecimal sumCollectedFines() { return java.math.BigDecimal.ZERO; }
        @Override public java.util.Map<String, Integer> getMonthlyBorrowingTrends() { return java.util.Map.of(); }
        @Override public java.util.Map<String, Integer> getTopBorrowedBooks(int limit) { return java.util.Map.of(); }
    }

    private static class MockAuditDao implements AuditDao {
        @Override public int insert(com.shelfspace.model.AuditLog log) { return 1; }
        @Override public java.util.List<com.shelfspace.model.AuditLog> findRecent(int l) { return java.util.List.of(); }
    }
}
