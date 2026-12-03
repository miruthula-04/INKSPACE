package com.shelfspace.service;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.AuditDaoImpl;
import com.shelfspace.dao.BookDao;
import com.shelfspace.dao.BookDaoImpl;
import com.shelfspace.dao.LoanDao;
import com.shelfspace.dao.LoanDaoImpl;
import com.shelfspace.dao.MemberDao;
import com.shelfspace.dao.MemberDaoImpl;
import com.shelfspace.dao.SettingsDao;
import com.shelfspace.dao.SettingsDaoImpl;
import com.shelfspace.model.AppSettings;
import com.shelfspace.model.AuditLog;
import com.shelfspace.model.Book;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import com.shelfspace.model.Member;
import com.shelfspace.util.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LendingService {
    private static final Logger logger = LoggerFactory.getLogger(LendingService.class);

    private final DatabaseManager dbManager;
    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;
    private final SettingsDao settingsDao;
    private final AuditDao auditDao;

    public LendingService(DatabaseManager dbManager, BookDao bookDao, MemberDao memberDao,
                          LoanDao loanDao, SettingsDao settingsDao, AuditDao auditDao) {
        this.dbManager = dbManager;
        this.bookDao = bookDao;
        this.memberDao = memberDao;
        this.loanDao = loanDao;
        this.settingsDao = settingsDao;
        this.auditDao = auditDao;
    }

    public LendingService() {
        this(DatabaseManager.getInstance(), new BookDaoImpl(), new MemberDaoImpl(),
             new LoanDaoImpl(), new SettingsDaoImpl(), new AuditDaoImpl());
    }

    public static class ReturnPreview {
        public final int loanId;
        public final String bookTitle;
        public final String memberName;
        public final LocalDate issueDate;
        public final LocalDate dueDate;
        public final LocalDate returnDate;
        public final long overdueDays;
        public final BigDecimal fineRate;
        public final int gracePeriodDays;
        public final BigDecimal calculatedFine;

        public ReturnPreview(int loanId, String bookTitle, String memberName,
                             LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                             long overdueDays, BigDecimal fineRate, int gracePeriodDays, BigDecimal calculatedFine) {
            this.loanId = loanId;
            this.bookTitle = bookTitle;
            this.memberName = memberName;
            this.issueDate = issueDate;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
            this.overdueDays = overdueDays;
            this.fineRate = fineRate;
            this.gracePeriodDays = gracePeriodDays;
            this.calculatedFine = calculatedFine;
        }
    }

    /**
     * Atomically issues a book to a member inside a strict database transaction.
     */
    public Loan issueBook(int bookId, int memberId, Integer issuedByUserId, LocalDate issueDate, Integer customDurationDays) {
        if (issueDate == null) issueDate = LocalDate.now();

        AppSettings settings = settingsDao.loadSettings();
        int durationDays = (customDurationDays != null && customDurationDays > 0) ? customDurationDays : settings.getLoanDurationDays();
        LocalDate dueDate = issueDate.plusDays(durationDays);
        int maxLoans = settings.getMaxLoansPerMember();

        Connection conn = null;
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Concurrency-safe lock on the book row
            String lockBookSql = "SELECT title, available_copies, total_copies FROM books WHERE id = ? FOR UPDATE";
            String bookTitle = "Book #" + bookId;
            int availableCopies = 0;
            try (PreparedStatement ps = conn.prepareStatement(lockBookSql)) {
                ps.setInt(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Book ID " + bookId + " does not exist.");
                    }
                    bookTitle = rs.getString("title");
                    availableCopies = rs.getInt("available_copies");
                }
            }

            if (availableCopies <= 0) {
                throw new IllegalStateException("Cannot issue '" + bookTitle + "'. Zero copies are currently available in the library.");
            }

            // 2. Validate Member
            Optional<Member> memberOpt = memberDao.findById(memberId);
            if (memberOpt.isEmpty()) {
                throw new IllegalArgumentException("Member ID " + memberId + " does not exist.");
            }
            Member member = memberOpt.get();
            if (!member.isActive()) {
                throw new IllegalStateException("Cannot issue book: Member " + member.getFullName() +
                        " has an " + member.getMembershipStatus().getDisplayName() + " account.");
            }

            // 3. Validate Loan Limits
            int activeLoans = memberDao.getActiveLoanCount(memberId);
            if (activeLoans >= maxLoans) {
                throw new IllegalStateException(String.format(
                        "Member %s has reached the maximum borrowing quota (%d of %d active loans).",
                        member.getFullName(), activeLoans, maxLoans
                ));
            }

            // 4. Create Loan
            Loan loan = new Loan();
            loan.setBookId(bookId);
            loan.setMemberId(memberId);
            loan.setIssuedByUserId(issuedByUserId);
            loan.setIssueDate(issueDate);
            loan.setDueDate(dueDate);
            loan.setLoanStatus(LoanStatus.ISSUED);
            loan.setFineAmount(BigDecimal.ZERO);

            int loanId = loanDao.insert(conn, loan);
            if (loanId <= 0) {
                throw new SQLException("Failed to generate loan record.");
            }
            loan.setId(loanId);

            // 5. Concurrency-safe inventory decrement
            boolean inventoryUpdated = bookDao.updateAvailableCopies(conn, bookId, -1);
            if (!inventoryUpdated) {
                throw new SQLException("Failed to decrement book inventory. Operation aborted.");
            }

            // 6. Commit transaction
            conn.commit();
            logger.info("Successfully issued loan #{} (Book ID {}, Member ID {})", loanId, bookId, memberId);

            auditDao.insert(new AuditLog(issuedByUserId, "ISSUE_BOOK", "LOAN", String.valueOf(loanId),
                    String.format("Issued '%s' to %s (Due: %s)", bookTitle, member.getFullName(), DateUtil.formatDate(dueDate))));

            return loan;
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.warn("Rolled back failed issue transaction for Book {} / Member {}: {}", bookId, memberId, ex.getMessage());
                } catch (SQLException rbEx) {
                    logger.error("Failed to rollback transaction", rbEx);
                }
            }
            if (ex instanceof RuntimeException) {
                throw (RuntimeException) ex;
            }
            throw new RuntimeException("Loan issuance failed: " + ex.getMessage(), ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Preview calculation for returning a loan before committing to database.
     */
    public ReturnPreview previewReturn(int loanId, LocalDate returnDate) {
        if (returnDate == null) returnDate = LocalDate.now();

        Optional<Loan> opt = loanDao.findById(loanId);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Loan record #" + loanId + " not found.");
        }
        Loan loan = opt.get();
        if (loan.getLoanStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException("Loan #" + loanId + " has already been returned.");
        }

        AppSettings settings = settingsDao.loadSettings();
        int gracePeriod = settings.getGracePeriodDays();
        BigDecimal fineRate = settings.getFinePerDay();

        long overdueDays = DateUtil.calculateOverdueDays(loan.getDueDate(), returnDate, gracePeriod);
        BigDecimal fine = fineRate.multiply(BigDecimal.valueOf(overdueDays));

        return new ReturnPreview(
                loan.getId(), loan.getBookTitle(), loan.getMemberName(),
                loan.getIssueDate(), loan.getDueDate(), returnDate,
                overdueDays, fineRate, gracePeriod, fine
        );
    }

    /**
     * Atomically returns a book inside a strict database transaction.
     */
    public boolean returnBook(int loanId, Integer returnedByUserId, LocalDate returnDate, boolean waiveFine, String waiverReason) {
        if (returnDate == null) returnDate = LocalDate.now();

        if (waiveFine && (!com.shelfspace.util.ValidationUtil.isNotBlank(waiverReason))) {
            throw new IllegalArgumentException("A justification reason must be specified when waiving overdue fines.");
        }

        Connection conn = null;
        try {
            conn = dbManager.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Lock Loan Row FOR UPDATE
            Optional<Loan> lockedOpt = loanDao.lockLoanForUpdate(conn, loanId);
            if (lockedOpt.isEmpty()) {
                throw new IllegalArgumentException("Loan record #" + loanId + " does not exist.");
            }
            Loan loan = lockedOpt.get();

            if (loan.getLoanStatus() == LoanStatus.RETURNED) {
                throw new IllegalStateException("Duplicate return prevented: Loan #" + loanId + " is already marked as RETURNED.");
            }

            // 2. Compute fine
            AppSettings settings = settingsDao.loadSettings();
            int gracePeriod = settings.getGracePeriodDays();
            BigDecimal fineRate = settings.getFinePerDay();
            long overdueDays = DateUtil.calculateOverdueDays(loan.getDueDate(), returnDate, gracePeriod);
            BigDecimal fine = fineRate.multiply(BigDecimal.valueOf(overdueDays));

            if (waiveFine) {
                logger.info("Librarian waived fine of ${} for Loan #{} with reason: {}", fine, loanId, waiverReason);
            }

            // 3. Update Loan record
            boolean loanUpdated = loanDao.updateReturn(conn, loanId, returnDate, fine, returnedByUserId, waiveFine, waiverReason);
            if (!loanUpdated) {
                throw new SQLException("Failed to update loan record.");
            }

            // 4. Concurrency-safe inventory increment
            boolean inventoryUpdated = bookDao.updateAvailableCopies(conn, loan.getBookId(), 1);
            if (!inventoryUpdated) {
                throw new SQLException("Failed to restore available copy count for Book ID " + loan.getBookId());
            }

            // 5. Commit transaction
            conn.commit();
            logger.info("Successfully completed return for Loan #{} (Fine: ${}, Waived: {})", loanId, fine, waiveFine);

            auditDao.insert(new AuditLog(returnedByUserId, "RETURN_BOOK", "LOAN", String.valueOf(loanId),
                    String.format("Returned book for Loan #%d. Fine: $%.2f%s",
                            loanId, fine.doubleValue(), waiveFine ? " (Waived: " + waiverReason + ")" : "")));

            return true;
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.warn("Rolled back failed return transaction for Loan #{}: {}", loanId, ex.getMessage());
                } catch (SQLException rbEx) {
                    logger.error("Failed to rollback return transaction", rbEx);
                }
            }
            if (ex instanceof RuntimeException) {
                throw (RuntimeException) ex;
            }
            throw new RuntimeException("Book return failed: " + ex.getMessage(), ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    public List<Loan> getAllLoans(String search, LoanStatus status, Integer memberId, Integer bookId, LocalDate startDate, LocalDate endDate) {
        return loanDao.findAll(search, status, memberId, bookId, startDate, endDate);
    }

    public List<Loan> getOverdueLoans() {
        return loanDao.findOverdueLoans();
    }

    public Optional<Loan> getLoanById(int id) {
        return loanDao.findById(id);
    }
}
