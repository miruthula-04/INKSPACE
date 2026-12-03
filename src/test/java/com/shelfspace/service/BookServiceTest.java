package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.BookDao;
import com.shelfspace.dao.CategoryDao;
import com.shelfspace.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BookServiceTest {

    private BookService bookService;
    private MockBookDao mockBookDao;

    @BeforeEach
    void setUp() {
        mockBookDao = new MockBookDao();
        bookService = new BookService(mockBookDao, new MockCategoryDao(), new MockAuditDao());
    }

    @Test
    @DisplayName("Should validate required book fields")
    void shouldValidateRequiredFields() {
        Book invalidBook = new Book();
        invalidBook.setTitle("");
        assertThatThrownBy(() -> bookService.saveBook(invalidBook, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should enforce safe deletion rule when loans exist")
    void shouldBlockDeletionWhenLoansExist() {
        Book book = new Book(1, "9780132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 1, "CS", 2008, "A-1", 5, 4);
        mockBookDao.book = book;
        mockBookDao.hasLoans = true;

        assertThatThrownBy(() -> bookService.deleteBook(1, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("historical or active loan records depend on it");
    }

    @Test
    @DisplayName("Should allow safe deletion when no loans exist")
    void shouldAllowDeletionWhenZeroLoans() {
        Book book = new Book(2, "9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 1, "CS", 2018, "A-2", 3, 3);
        mockBookDao.book = book;
        mockBookDao.hasLoans = false;

        boolean deleted = bookService.deleteBook(2, 1);
        assertThat(deleted).isTrue();
    }

    // Lightweight mock implementations for unit testing
    private static class MockBookDao implements BookDao {
        Book book;
        boolean hasLoans = false;

        @Override public java.util.List<Book> findAll(String q, Integer c, Boolean a) { return java.util.List.of(book); }
        @Override public Optional<Book> findById(int id) { return Optional.ofNullable(book); }
        @Override public Optional<Book> findByIsbn(String isbn) { return Optional.empty(); }
        @Override public int insert(Book b) { return 100; }
        @Override public boolean update(Book b) { return true; }
        @Override public boolean delete(int id) { return true; }
        @Override public boolean updateAvailableCopies(java.sql.Connection c, int id, int d) { return true; }
        @Override public boolean hasActiveOrHistoricalLoans(int id) { return hasLoans; }
        @Override public int countTotalTitles() { return 1; }
        @Override public int countTotalCopies() { return 5; }
        @Override public int countAvailableCopies() { return 4; }
    }

    private static class MockCategoryDao implements CategoryDao {
        @Override public java.util.List<com.shelfspace.model.Category> findAll() { return java.util.List.of(); }
        @Override public Optional<com.shelfspace.model.Category> findById(int id) { return Optional.empty(); }
        @Override public Optional<com.shelfspace.model.Category> findByName(String n) { return Optional.empty(); }
        @Override public int insert(com.shelfspace.model.Category c) { return 1; }
    }

    private static class MockAuditDao implements AuditDao {
        @Override public int insert(com.shelfspace.model.AuditLog log) { return 1; }
        @Override public java.util.List<com.shelfspace.model.AuditLog> findRecent(int l) { return java.util.List.of(); }
    }
}
