package com.shelfspace.dao;

import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface LoanDao {
    Optional<Loan> findById(int id);
    List<Loan> findAll(String searchQuery, LoanStatus status, Integer memberId, Integer bookId, LocalDate startDate, LocalDate endDate);
    List<Loan> findActiveLoansByMember(int memberId);
    List<Loan> findOverdueLoans();
    int insert(Connection conn, Loan loan) throws SQLException;
    boolean updateReturn(Connection conn, int loanId, LocalDate returnDate, BigDecimal fine, Integer returnedByUserId, boolean waived, String waiverReason) throws SQLException;
    boolean updateStatus(Connection conn, int loanId, LoanStatus status) throws SQLException;
    Optional<Loan> lockLoanForUpdate(Connection conn, int loanId) throws SQLException;
    int countActiveLoans();
    int countOverdueLoans();
    BigDecimal sumOutstandingFines();
    BigDecimal sumCollectedFines();
    Map<String, Integer> getMonthlyBorrowingTrends();
    Map<String, Integer> getTopBorrowedBooks(int limit);
}
