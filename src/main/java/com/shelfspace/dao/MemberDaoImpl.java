package com.shelfspace.dao;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.Member;
import com.shelfspace.model.MemberStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MemberDaoImpl implements MemberDao {
    private static final Logger logger = LoggerFactory.getLogger(MemberDaoImpl.class);
    private final DatabaseManager dbManager;

    public MemberDaoImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public MemberDaoImpl() {
        this(DatabaseManager.getInstance());
    }

    @Override
    public List<Member> findAll(String searchQuery, MemberStatus status) {
        List<Member> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT m.*, (" +
                "   SELECT COUNT(*) FROM loans l " +
                "   WHERE l.member_id = m.id AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE')" +
                ") AS active_loans_count FROM members m WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            String q = "%" + searchQuery.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(m.full_name) LIKE ? OR LOWER(m.member_code) LIKE ? OR LOWER(m.email) LIKE ? OR LOWER(m.department) LIKE ? OR LOWER(m.identifier_number) LIKE ?) ");
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
            params.add(q);
        }

        if (status != null) {
            sql.append("AND m.membership_status = ? ");
            params.add(status.name());
        }

        sql.append("ORDER BY m.id DESC");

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
            logger.error("Error retrieving members: {}", e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<Member> findById(int id) {
        String sql = "SELECT m.*, (" +
                     "   SELECT COUNT(*) FROM loans l " +
                     "   WHERE l.member_id = m.id AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE')" +
                     ") AS active_loans_count FROM members m WHERE m.id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding member by id {}: {}", id, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Member> findByCode(String memberCode) {
        String sql = "SELECT m.*, (" +
                     "   SELECT COUNT(*) FROM loans l " +
                     "   WHERE l.member_id = m.id AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE')" +
                     ") AS active_loans_count FROM members m WHERE LOWER(m.member_code) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding member by code {}: {}", memberCode, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Member> findByEmail(String email) {
        String sql = "SELECT m.*, (" +
                     "   SELECT COUNT(*) FROM loans l " +
                     "   WHERE l.member_id = m.id AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE')" +
                     ") AS active_loans_count FROM members m WHERE LOWER(m.email) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding member by email {}: {}", email, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<Member> findByIdentifier(String identifierNumber) {
        String sql = "SELECT m.*, (" +
                     "   SELECT COUNT(*) FROM loans l " +
                     "   WHERE l.member_id = m.id AND (l.loan_status = 'ISSUED' OR l.loan_status = 'OVERDUE')" +
                     ") AS active_loans_count FROM members m WHERE LOWER(m.identifier_number) = LOWER(?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, identifierNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding member by identifier {}: {}", identifierNumber, e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public int insert(Member member) {
        String sql = "INSERT INTO members (member_code, full_name, email, phone, department, identifier_number, membership_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, member.getMemberCode().trim());
            ps.setString(2, member.getFullName().trim());
            ps.setString(3, member.getEmail().trim());
            ps.setString(4, member.getPhone().trim());
            ps.setString(5, member.getDepartment().trim());
            ps.setString(6, member.getIdentifierNumber().trim());
            ps.setString(7, member.getMembershipStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    member.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting member {}: {}", member.getFullName(), e.getMessage());
            throw new RuntimeException("Database error saving member: " + e.getMessage(), e);
        }
        return -1;
    }

    @Override
    public boolean update(Member member) {
        String sql = "UPDATE members SET member_code = ?, full_name = ?, email = ?, phone = ?, " +
                     "department = ?, identifier_number = ?, membership_status = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getMemberCode().trim());
            ps.setString(2, member.getFullName().trim());
            ps.setString(3, member.getEmail().trim());
            ps.setString(4, member.getPhone().trim());
            ps.setString(5, member.getDepartment().trim());
            ps.setString(6, member.getIdentifierNumber().trim());
            ps.setString(7, member.getMembershipStatus().name());
            ps.setInt(8, member.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating member {}: {}", member.getId(), e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateStatus(int memberId, MemberStatus status) {
        String sql = "UPDATE members SET membership_status = ? WHERE id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating status for member {}: {}", memberId, e.getMessage());
            return false;
        }
    }

    @Override
    public int getActiveLoanCount(int memberId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id = ? AND (loan_status = 'ISSUED' OR loan_status = 'OVERDUE')";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error getting active loan count for member {}: {}", memberId, e.getMessage());
        }
        return 0;
    }

    @Override
    public boolean hasHistoricalLoans(int memberId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE member_id = ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Error checking historical loans for member {}: {}", memberId, e.getMessage());
        }
        return false;
    }

    @Override
    public int countTotalMembers() {
        String sql = "SELECT COUNT(*) FROM members";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting members: {}", e.getMessage());
        }
        return 0;
    }

    @Override
    public int countActiveMembers() {
        String sql = "SELECT COUNT(*) FROM members WHERE membership_status = 'ACTIVE'";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting active members: {}", e.getMessage());
        }
        return 0;
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setMemberCode(rs.getString("member_code"));
        m.setFullName(rs.getString("full_name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setDepartment(rs.getString("department"));
        m.setIdentifierNumber(rs.getString("identifier_number"));
        m.setMembershipStatus(MemberStatus.fromString(rs.getString("membership_status")));
        try {
            m.setActiveLoansCount(rs.getInt("active_loans_count"));
        } catch (SQLException ignored) {}
        if (rs.getTimestamp("created_at") != null) {
            m.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return m;
    }
}
