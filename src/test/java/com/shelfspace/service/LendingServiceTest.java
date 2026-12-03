package com.shelfspace.service;

import com.shelfspace.dao.LoanDao;
import com.shelfspace.model.AppSettings;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import com.shelfspace.util.DateUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LendingServiceTest {

    @Test
    @DisplayName("Should calculate overdue days factoring in grace period")
    void shouldCalculateOverdueWithGracePeriod() {
        LocalDate dueDate = LocalDate.of(2026, 10, 10);
        int gracePeriodDays = 2;

        // Returned on due date -> 0 overdue days
        assertThat(DateUtil.calculateOverdueDays(dueDate, LocalDate.of(2026, 10, 10), gracePeriodDays)).isEqualTo(0);

        // Returned 1 day after due date (within 2-day grace period) -> 0 overdue days
        assertThat(DateUtil.calculateOverdueDays(dueDate, LocalDate.of(2026, 10, 11), gracePeriodDays)).isEqualTo(0);

        // Returned 2 days after due date (exactly at 2-day grace period) -> 0 overdue days
        assertThat(DateUtil.calculateOverdueDays(dueDate, LocalDate.of(2026, 10, 12), gracePeriodDays)).isEqualTo(0);

        // Returned 5 days after due date (exceeds grace period) -> 5 overdue days
        assertThat(DateUtil.calculateOverdueDays(dueDate, LocalDate.of(2026, 10, 15), gracePeriodDays)).isEqualTo(5);
    }

    @Test
    @DisplayName("Should accurately calculate overdue fine amount")
    void shouldCalculateAccurateFine() {
        LocalDate dueDate = LocalDate.of(2026, 10, 1);
        LocalDate returnDate = LocalDate.of(2026, 10, 11); // 10 days late
        int gracePeriodDays = 2; // exceeded!
        BigDecimal fineRatePerDay = new BigDecimal("1.50");

        long overdueDays = DateUtil.calculateOverdueDays(dueDate, returnDate, gracePeriodDays);
        assertThat(overdueDays).isEqualTo(10);

        BigDecimal totalFine = fineRatePerDay.multiply(BigDecimal.valueOf(overdueDays));
        assertThat(totalFine).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Should prevent return of already returned loans")
    void shouldPreventDuplicateReturns() {
        MockLoanDao mockLoanDao = new MockLoanDao();
        Loan returnedLoan = new Loan(99, 1, 1, LocalDate.now().minusDays(10), LocalDate.now().minusDays(2), LoanStatus.RETURNED);
        mockLoanDao.loan = returnedLoan;

        // Construct service with mock loan dao
        LendingService service = new LendingService(null, null, null, mockLoanDao, null, null);

        assertThatThrownBy(() -> service.previewReturn(99, LocalDate.now()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already been returned");
    }

    private static class MockLoanDao implements LoanDao {
        Loan loan;
        @Override public Optional<Loan> findById(int id) { return Optional.ofNullable(loan); }
        @Override public java.util.List<Loan> findAll(String q, LoanStatus s, Integer m, Integer b, LocalDate st, LocalDate e) { return java.util.List.of(); }
        @Override public java.util.List<Loan> findActiveLoansByMember(int m) { return java.util.List.of(); }
        @Override public java.util.List<Loan> findOverdueLoans() { return java.util.List.of(); }
        @Override public int insert(java.sql.Connection c, Loan l) { return 1; }
        @Override public boolean updateReturn(java.sql.Connection c, int id, LocalDate r, BigDecimal f, Integer u, boolean w, String wr) { return true; }
        @Override public boolean updateStatus(java.sql.Connection c, int id, LoanStatus s) { return true; }
        @Override public Optional<Loan> lockLoanForUpdate(java.sql.Connection c, int id) { return Optional.ofNullable(loan); }
        @Override public int countActiveLoans() { return 0; }
        @Override public int countOverdueLoans() { return 0; }
        @Override public BigDecimal sumOutstandingFines() { return BigDecimal.ZERO; }
        @Override public BigDecimal sumCollectedFines() { return BigDecimal.ZERO; }
        @Override public java.util.Map<String, Integer> getMonthlyBorrowingTrends() { return java.util.Map.of(); }
        @Override public java.util.Map<String, Integer> getTopBorrowedBooks(int limit) { return java.util.Map.of(); }
    }
}
