package com.shelfspace.dao;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.Loan;
import com.shelfspace.model.LoanStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {
    private static final Logger logger = LoggerFactory.getLogger(LoanDaoImpl.class);
    private final DatabaseManager dbManager;

    public LoanDaoImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public LoanDaoImpl() {
        this(DatabaseManager.getInstance());
    }

    private static final String BASE_SELECT =
            "SELECT l.*, b.title AS book_title, b.isbn AS book_isbn, " +
            "m.full_name AS member_name, m.member_code AS member_code, " +
            "u1.full_name AS issued_by_user_name, u2.full_name AS returned_by_user_name " +
            "FROM loans l " +
            "JOIN books b ON l.book_id = b.id " +
            "JOIN members m ON l.member_id = m.id " +
            "LEFT JOIN users u1 ON l.issued_by_user_id = u1.id " +
            "LEFT JOIN users u2 ON l.returned_by_user_id = u2.id ";

    @Override
    public Optional<Loan> findById(int id) {
        String sql = BASE_SELECT + "WHERE l.id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding loan by id {}: {}", id, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll(String searchQuery, LoanStatus status, Integer memberId, Integer bookId, LocalDate startDate, LocalDate endDate) {
        List<Loan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String q = "%" + searchQuery.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(b.title) LIKE ? OR LOWER(b.isbn) LIKE ? OR LOWER(m.full_name) LIKE ? OR LOWER(m.member_code) LIKE ? OR CAST(l.id AS CHAR) LIKE ?) ");
            for (int i = 0; i < 5; i++) params.add(q);
        }

        if (status != null) {
            sql.append("AND l.loan_status = ? ");
            params.add(status.name());
        }

        if (memberId != null && memberId > 0) {
            sql.append("AND l.member_id = ? ");
            params.add(memberId);
        }

        if (bookId != null && bookId > 0) {
            sql.append("AND l.book_id = ? ");
            params.add(bookId);
        }

        if (startDate != null) {
            sql.append("AND l.issue_date >= ? ");
            params.add(Date.valueOf(startDate));
        }

        if (endDate != null) {
            sql.append("AND l.issue_date <= ? ");
            params.add(Date.valueOf(endDate));
        }

        sql.append("ORDER BY l.id DESC");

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
            logger.error("Error retrieving loans: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public List<Loan> findActiveLoansByMember(int memberId) {
        List<Loan> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE l.member_id = ? AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE') ORDER BY l.due_date ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding active loans for member {}: {}", memberId, e.getMessage());
        }
        return list;
    }

    @Override
    public List<Loan> findOverdueLoans() {
        List<Loan> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE l.loan_status = 'OVERDUE' OR (l.loan_status = 'ISSUED' AND l.due_date < CURRENT_DATE) ORDER BY l.due_date ASC";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving overdue loans: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public int insert(Connection conn, Loan loan) throws SQLException {
        String sql = "INSERT INTO loans (book_id, member_id, issued_by_user_id, issue_date, due_date, fine_amount, fine_paid, fine_waived, loan_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            if (loan.getIssuedByUserId() != null) {
                ps.setInt(3, loan.getIssuedByUserId());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setDate(4, Date.valueOf(loan.getIssueDate()));
            ps.setDate(5, Date.valueOf(loan.getDueDate()));
            ps.setBigDecimal(6, loan.getFineAmount());
            ps.setBoolean(7, loan.isFinePaid());
            ps.setBoolean(8, loan.isFineWaived());
            ps.setString(9, loan.getLoanStatus().name());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    loan.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean updateReturn(Connection conn, int loanId, LocalDate returnDate, BigDecimal fine, Integer returnedByUserId, boolean waived, String waiverReason) throws SQLException {
        String sql = "UPDATE loans SET return_date = ?, fine_amount = ?, returned_by_user_id = ?, " +
                     "fine_waived = ?, waiver_reason = ?, fine_paid = ?, loan_status = 'RETURNED' WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(returnDate));
            ps.setBigDecimal(2, fine != null ? fine : BigDecimal.ZERO);
            if (returnedByUserId != null) {
                ps.setInt(3, returnedByUserId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setBoolean(4, waived);
            ps.setString(5, waiverReason);
            ps.setBoolean(6, waived || (fine == null || fine.compareTo(BigDecimal.ZERO) == 0));
            ps.setInt(7, loanId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatus(Connection conn, int loanId, LoanStatus status) throws SQLException {
        String sql = "UPDATE loans SET loan_status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, loanId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Loan> lockLoanForUpdate(Connection conn, int loanId) throws SQLException {
        String sql = BASE_SELECT + "WHERE l.id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public int countActiveLoans() {
        String sql = "SELECT COUNT(*) FROM loans WHERE loan_status = 'ISSUED' OR loan_status = 'OVERDUE'";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting active loans: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public int countOverdueLoans() {
        String sql = "SELECT COUNT(*) FROM loans WHERE loan_status = 'OVERDUE' OR (loan_status = 'ISSUED' AND due_date < CURRENT_DATE)";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting overdue loans: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public BigDecimal sumOutstandingFines() {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM loans WHERE fine_paid = FALSE AND fine_waived = FALSE";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            logger.error("Error summing outstanding fines: {}", e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal sumCollectedFines() {
        String sql = "SELECT COALESCE(SUM(fine_amount), 0) FROM loans WHERE fine_paid = TRUE AND fine_waived = FALSE";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            logger.error("Error summing collected fines: {}", e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    @Override
    public Map<String, Integer> getMonthlyBorrowingTrends() {
        Map<String, Integer> trends = new LinkedHashMap<>();
        String sql = "SELECT issue_date, COUNT(*) as cnt FROM loans GROUP BY issue_date ORDER BY issue_date DESC";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Date d = rs.getDate("issue_date");
                if (d != null) {
                    String monthYear = d.toLocalDate().getMonth().name().substring(0, 3) + " " + d.toLocalDate().getYear();
                    trends.put(monthYear, trends.getOrDefault(monthYear, 0) + rs.getInt("cnt"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching borrowing trends: {}", e.getMessage());
        }
        return trends;
    }

    @Override
    public Map<String, Integer> getTopBorrowedBooks(int limit) {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT b.title, COUNT(l.id) as borrow_count " +
                     "FROM loans l JOIN books b ON l.book_id = b.id " +
                     "GROUP BY b.id, b.title ORDER BY borrow_count DESC LIMIT ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("title"), rs.getInt("borrow_count"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching top borrowed books: {}", e.getMessage());
        }
        return map;
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setBookId(rs.getInt("book_id"));
        l.setMemberId(rs.getInt("member_id"));
        int issuedBy = rs.getInt("issued_by_user_id");
        if (!rs.wasNull()) l.setIssuedByUserId(issuedBy);
        int returnedBy = rs.getInt("returned_by_user_id");
        if (!rs.wasNull()) l.setReturnedByUserId(returnedBy);

        Date issueD = rs.getDate("issue_date");
        if (issueD != null) l.setIssueDate(issueD.toLocalDate());
        Date dueD = rs.getDate("due_date");
        if (dueD != null) l.setDueDate(dueD.toLocalDate());
        Date returnD = rs.getDate("return_date");
        if (returnD != null) l.setReturnDate(returnD.toLocalDate());

        l.setFineAmount(rs.getBigDecimal("fine_amount"));
        l.setFinePaid(rs.getBoolean("fine_paid"));
        l.setFineWaived(rs.getBoolean("fine_waived"));
        l.setWaiverReason(rs.getString("waiver_reason"));
        l.setLoanStatus(LoanStatus.fromString(rs.getString("loan_status")));

        try { l.setBookTitle(rs.getString("book_title")); } catch (SQLException ignored) {}
        try { l.setBookIsbn(rs.getString("book_isbn")); } catch (SQLException ignored) {}
        try { l.setMemberName(rs.getString("member_name")); } catch (SQLException ignored) {}
        try { l.setMemberCode(rs.getString("member_code")); } catch (SQLException ignored) {}
        try { l.setIssuedByUserName(rs.getString("issued_by_user_name")); } catch (SQLException ignored) {}
        try { l.setReturnedByUserName(rs.getString("returned_by_user_name")); } catch (SQLException ignored) {}

        if (rs.getTimestamp("created_at") != null) {
            l.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return l;
    }
}
