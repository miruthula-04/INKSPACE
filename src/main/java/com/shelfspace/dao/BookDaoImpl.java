package com.shelfspace.dao;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {
    private static final Logger logger = LoggerFactory.getLogger(BookDaoImpl.class);
    private final DatabaseManager dbManager;

    public BookDaoImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public BookDaoImpl() {
        this(DatabaseManager.getInstance());
    }

    @Override
    public List<Book> findAll(String searchQuery, Integer categoryId, Boolean availableOnly) {
        List<Book> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT b.*, c.name AS category_name FROM books b " +
                "LEFT JOIN categories c ON b.category_id = c.id WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String q = "%" + searchQuery.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(b.title) LIKE ? OR LOWER(b.author) LIKE ? OR LOWER(b.isbn) LIKE ? OR LOWER(b.publisher) LIKE ?) ");
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (categoryId != null && categoryId > 0) {
            sql.append("AND b.category_id = ? ");
            params.add(categoryId);
        }

        if (Boolean.TRUE.equals(availableOnly)) {
            sql.append("AND b.available_copies > 0 ");
        }

        sql.append("ORDER BY b.id DESC");

        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving books: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<Book> findById(int id) {
        String sql = "SELECT b.*, c.name AS category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.id WHERE b.id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding book by id {}: {}", id, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = "SELECT b.*, c.name AS category_name FROM books b " +
                     "LEFT JOIN categories c ON b.category_id = c.id WHERE b.isbn = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, isbn.replaceAll("[-\\s]", "").trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding book by ISBN {}: {}", isbn, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public int insert(Book book) {
        String sql = "INSERT INTO books (isbn, title, author, publisher, category_id, publication_year, shelf_location, total_copies, available_copies) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn().replaceAll("[-\\s]", "").trim());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getPublisher());
            if (book.getCategoryId() != null && book.getCategoryId() > 0) {
                ps.setInt(5, book.getCategoryId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            if (book.getPublicationYear() != null) {
                ps.setInt(6, book.getPublicationYear());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setString(7, book.getShelfLocation());
            ps.setInt(8, book.getTotalCopies());
            ps.setInt(9, book.getAvailableCopies());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    book.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting book {}: {}", book.getTitle(), e.getMessage());
            throw new RuntimeException("Database error saving book: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, publisher = ?, category_id = ?, " +
                     "publication_year = ?, shelf_location = ?, total_copies = ?, available_copies = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn().replaceAll("[-\\s]", "").trim());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthor());
            ps.setString(4, book.getPublisher());
            if (book.getCategoryId() != null && book.getCategoryId() > 0) {
                ps.setInt(5, book.getCategoryId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            if (book.getPublicationYear() != null) {
                ps.setInt(6, book.getPublicationYear());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setString(7, book.getShelfLocation());
            ps.setInt(8, book.getTotalCopies());
            ps.setInt(9, book.getAvailableCopies());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating book {}: {}", book.getId(), e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting book {}: {}", id, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateAvailableCopies(Connection conn, int bookId, int delta) throws SQLException {
        String sql = "UPDATE books SET available_copies = available_copies + ? " +
                     "WHERE id = ? AND (available_copies + ?) >= 0 AND (available_copies + ?) <= total_copies";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, bookId);
            ps.setInt(3, delta);
            ps.setInt(4, delta);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hasActiveOrHistoricalLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE book_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("Error checking loans for book {}: {}", bookId, e.getMessage());
        }
        return false;
    }

    @Override
    public int countTotalTitles() {
        String sql = "SELECT COUNT(*) FROM books";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting titles: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public int countTotalCopies() {
        String sql = "SELECT COALESCE(SUM(total_copies), 0) FROM books";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting total copies: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public int countAvailableCopies() {
        String sql = "SELECT COALESCE(SUM(available_copies), 0) FROM books";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting available copies: {}", e.getMessage());
        }
        return 0;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setIsbn(rs.getString("isbn"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setPublisher(rs.getString("publisher"));
        int catId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            b.setCategoryId(catId);
        }
        try {
            b.setCategoryName(rs.getString("category_name"));
        } catch (SQLException ignored) {}
        int pubYear = rs.getInt("publication_year");
        if (!rs.wasNull()) {
            b.setPublicationYear(pubYear);
        }
        b.setShelfLocation(rs.getString("shelf_location"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        if (rs.getTimestamp("created_at") != null) {
            b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return b;
    }
}
