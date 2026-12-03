package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.AuditDaoImpl;
import com.shelfspace.dao.BookDao;
import com.shelfspace.dao.BookDaoImpl;
import com.shelfspace.dao.CategoryDao;
import com.shelfspace.dao.CategoryDaoImpl;
import com.shelfspace.model.AuditLog;
import com.shelfspace.model.Book;
import com.shelfspace.model.Category;
import com.shelfspace.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    private final BookDao bookDao;
    private final CategoryDao categoryDao;
    private final AuditDao auditDao;

    public BookService(BookDao bookDao, CategoryDao categoryDao, AuditDao auditDao) {
        this.bookDao = bookDao;
        this.categoryDao = categoryDao;
        this.auditDao = auditDao;
    }

    public BookService() {
        this(new BookDaoImpl(), new CategoryDaoImpl(), new AuditDaoImpl());
    }

    public List<Book> getAllBooks(String search, Integer categoryId, Boolean availableOnly) {
        return bookDao.findAll(search, categoryId, availableOnly);
    }

    public Optional<Book> getBookById(int id) {
        return bookDao.findById(id);
    }

    public Optional<Book> getBookByIsbn(String isbn) {
        return bookDao.findByIsbn(isbn);
    }

    public Book saveBook(Book book, Integer currentUserId) {
        validateBook(book);

        // Normalize ISBN
        String cleanIsbn = book.getIsbn().replaceAll("[-\\s]", "").trim();
        book.setIsbn(cleanIsbn);

        // Check ISBN uniqueness
        Optional<Book> existingWithIsbn = bookDao.findByIsbn(cleanIsbn);
        if (existingWithIsbn.isPresent() && existingWithIsbn.get().getId() != book.getId()) {
            throw new IllegalArgumentException("A book with ISBN '" + cleanIsbn + "' already exists: " + existingWithIsbn.get().getTitle());
        }

        if (book.getId() <= 0) {
            // New Book
            int id = bookDao.insert(book);
            book.setId(id);
            auditDao.insert(new AuditLog(currentUserId, "CREATE_BOOK", "BOOK", String.valueOf(id), "Added book: " + book.getTitle()));
            logger.info("Book created with id: {}", id);
        } else {
            // Update Book
            Optional<Book> currentOpt = bookDao.findById(book.getId());
            if (currentOpt.isEmpty()) {
                throw new IllegalArgumentException("Book not found with ID: " + book.getId());
            }

            Book current = currentOpt.get();
            int currentlyBorrowed = current.getBorrowedCopies();

            // Total copies cannot be less than currently borrowed copies
            if (book.getTotalCopies() < currentlyBorrowed) {
                throw new IllegalArgumentException(String.format(
                        "Cannot reduce total copies to %d. There are currently %d active loans out for this book.",
                        book.getTotalCopies(), currentlyBorrowed
                ));
            }

            // Recalculate available copies based on updated total
            int newAvailable = book.getTotalCopies() - currentlyBorrowed;
            book.setAvailableCopies(newAvailable);

            boolean updated = bookDao.update(book);
            if (!updated) {
                throw new RuntimeException("Failed to update book record.");
            }
            auditDao.insert(new AuditLog(currentUserId, "UPDATE_BOOK", "BOOK", String.valueOf(book.getId()), "Updated book: " + book.getTitle()));
            logger.info("Book updated: ID {}", book.getId());
        }
        return book;
    }

    public boolean deleteBook(int id, Integer currentUserId) {
        Optional<Book> opt = bookDao.findById(id);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Book not found with ID: " + id);
        }

        Book book = opt.get();
        if (bookDao.hasActiveOrHistoricalLoans(id)) {
            throw new IllegalStateException(String.format(
                    "Cannot delete '%s' (ID: %d) because historical or active loan records depend on it. " +
                    "To remove from circulation, edit the book to have 0 copies.",
                    book.getTitle(), id
            ));
        }

        boolean deleted = bookDao.delete(id);
        if (deleted) {
            auditDao.insert(new AuditLog(currentUserId, "DELETE_BOOK", "BOOK", String.valueOf(id), "Deleted book: " + book.getTitle()));
            logger.info("Safely deleted book: ID {}", id);
        }
        return deleted;
    }

    public void validateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book data cannot be null.");
        }
        if (!ValidationUtil.isNotBlank(book.getTitle())) {
            throw new IllegalArgumentException("Book title is required.");
        }
        if (!ValidationUtil.isNotBlank(book.getAuthor())) {
            throw new IllegalArgumentException("Author is required.");
        }
        if (!ValidationUtil.isNotBlank(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN is required.");
        }
        if (!ValidationUtil.isValidIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("Invalid ISBN format. Must be a valid 10 or 13-digit ISBN.");
        }
        if (book.getPublicationYear() != null && !ValidationUtil.isValidYear(book.getPublicationYear())) {
            throw new IllegalArgumentException("Publication year must be a realistic 4-digit calendar year.");
        }
        if (book.getTotalCopies() <= 0) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        if (book.getAvailableCopies() < 0 || book.getAvailableCopies() > book.getTotalCopies()) {
            throw new IllegalArgumentException("Available copies must be between 0 and total copies.");
        }
    }

    public List<Category> getAllCategories() {
        return categoryDao.findAll();
    }

    public Category createCategory(String name, String desc) {
        if (!ValidationUtil.isNotBlank(name)) {
            throw new IllegalArgumentException("Category name is required.");
        }
        Optional<Category> existing = categoryDao.findByName(name.trim());
        if (existing.isPresent()) {
            return existing.get();
        }
        Category cat = new Category(0, name.trim(), desc != null ? desc.trim() : "");
        int id = categoryDao.insert(cat);
        cat.setId(id);
        return cat;
    }
}
