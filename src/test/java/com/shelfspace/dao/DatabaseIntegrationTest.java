package com.shelfspace.dao;

import com.shelfspace.config.AppConfig;
import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.Book;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import com.shelfspace.service.LendingService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DatabaseIntegrationTest {

    private static DatabaseManager dbManager;
    private static BookDao bookDao;
    private static MemberDao memberDao;
    private static LoanDao loanDao;
    private static LendingService lendingService;

    @BeforeAll
    static void setUpDatabase() {
        // Configure isolated in-memory test database
        AppConfig config = AppConfig.getInstance();
        config.setDbType("h2");
        config.setFallbackToH2Allowed(true);

        dbManager = DatabaseManager.getInstance();
        dbManager.initializeDataSource();

        bookDao = new BookDaoImpl(dbManager);
        memberDao = new MemberDaoImpl(dbManager);
        loanDao = new LoanDaoImpl(dbManager);
        lendingService = new LendingService(dbManager, bookDao, memberDao, loanDao,
                new SettingsDaoImpl(dbManager), new AuditDaoImpl(dbManager));
    }

    @Test
    @DisplayName("Should execute transactional book issue and return with inventory synchronization")
    void shouldExecuteIssueAndReturnWorkflow() {
        // 1. Create unique test book
        Book testBook = new Book();
        testBook.setIsbn("9781617294945");
        testBook.setTitle("Integration Algorithms");
        testBook.setAuthor("Test Author");
        testBook.setTotalCopies(3);
        testBook.setAvailableCopies(3);
        int bookId = bookDao.insert(testBook);
        assertThat(bookId).isGreaterThan(0);

        // 2. Create unique test member
        Member testMember = new Member(0, "MEM-TEST-1", "Integration Tester", "tester1@college.edu", "555-9988", "CS", "STU-TEST-1", MemberStatus.ACTIVE);
        int memberId = memberDao.insert(testMember);
        assertThat(memberId).isGreaterThan(0);

        // 3. Issue Book
        Loan loan = lendingService.issueBook(bookId, memberId, 1, LocalDate.now(), 14);
        assertThat(loan).isNotNull();
        assertThat(loan.getId()).isGreaterThan(0);

        // Verify available copies decreased by 1
        Book afterIssue = bookDao.findById(bookId).orElseThrow();
        assertThat(afterIssue.getAvailableCopies()).isEqualTo(2);

        // 4. Return Book
        boolean returned = lendingService.returnBook(loan.getId(), 1, LocalDate.now(), false, null);
        assertThat(returned).isTrue();

        // Verify available copies restored to 3
        Book afterReturn = bookDao.findById(bookId).orElseThrow();
        assertThat(afterReturn.getAvailableCopies()).isEqualTo(3);

        // Verify loan status is RETURNED
        Loan updatedLoan = loanDao.findById(loan.getId()).orElseThrow();
        assertThat(updatedLoan.getLoanStatus()).isEqualTo(LoanStatus.RETURNED);
        assertThat(updatedLoan.getReturnDate()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("Should reject issuance and rollback transaction when available copies is zero")
    void shouldRollbackWhenZeroAvailableCopies() {
        // Create book with 1 copy
        Book testBook = new Book();
        testBook.setIsbn("9781492040798");
        testBook.setTitle("Zero Copy Test Book");
        testBook.setAuthor("Test Author");
        testBook.setTotalCopies(1);
        testBook.setAvailableCopies(0); // Zero available!
        int bookId = bookDao.insert(testBook);

        Member testMember = new Member(0, "MEM-TEST-2", "Zero Copy Patron", "tester2@college.edu", "555-9989", "CS", "STU-TEST-2", MemberStatus.ACTIVE);
        int memberId = memberDao.insert(testMember);

        // Attempting to issue should throw IllegalStateException
        assertThatThrownBy(() -> lendingService.issueBook(bookId, memberId, 1, LocalDate.now(), 14))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Zero copies are currently available");

        // Verify inventory remained unchanged at 0
        Book checkBook = bookDao.findById(bookId).orElseThrow();
        assertThat(checkBook.getAvailableCopies()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should reject issuance to inactive member")
    void shouldRejectIssuanceToInactiveMember() {
        Book testBook = new Book();
        testBook.setIsbn("9781449331818");
        testBook.setTitle("Inactive Member Book");
        testBook.setAuthor("Test Author");
        testBook.setTotalCopies(5);
        testBook.setAvailableCopies(5);
        int bookId = bookDao.insert(testBook);

        Member inactiveMember = new Member(0, "MEM-TEST-3", "Inactive Student", "inactive@college.edu", "555-9990", "CS", "STU-TEST-3", MemberStatus.INACTIVE);
        int memberId = memberDao.insert(inactiveMember);

        assertThatThrownBy(() -> lendingService.issueBook(bookId, memberId, 1, LocalDate.now(), 14))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Inactive");

        // Available copies must remain 5
        Book checkBook = bookDao.findById(bookId).orElseThrow();
        assertThat(checkBook.getAvailableCopies()).isEqualTo(5);
    }
}
