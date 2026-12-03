package com.shelfspace.dao;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.AuditLog;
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

public class AuditDaoImpl implements AuditDao {
    private static final Logger logger = LoggerFactory.getLogger(AuditDaoImpl.class);
    private final DatabaseManager dbManager;

    public AuditDaoImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public AuditDaoImpl() {
        this(DatabaseManager.getInstance());
    }

    @Override
    public int insert(AuditLog log) {
        String sql = "INSERT INTO audit_logs (user_id, action_type, entity_type, entity_id, details) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (log.getUserId() != null) {
                ps.setInt(1, log.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getActionType());
            ps.setString(3, log.getEntityType());
            ps.setString(4, log.getEntityId());
            ps.setString(5, log.getDetails());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    log.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            logger.error("Error writing audit log: {}", e.getMessage());
        }
        return -1;
    }

    @Override
    public List<AuditLog> findRecent(int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = "SELECT a.*, u.username FROM audit_logs a LEFT JOIN users u ON a.user_id = u.id ORDER BY a.id DESC LIMIT ?";
        try (Connection conn = dbManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getInt("id"));
                    int uid = rs.getInt("user_id");
                    if (!rs.wasNull()) log.setUserId(uid);
                    log.setUsername(rs.getString("username"));
                    log.setActionType(rs.getString("action_type"));
                    log.setEntityType(rs.getString("entity_type"));
                    log.setEntityId(rs.getString("entity_id"));
                    log.setDetails(rs.getString("details"));
                    if (rs.getTimestamp("created_at") != null) {
                        log.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    }
                    list.add(log);
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving recent audit logs: {}", e.getMessage());
        }
        return list;
    }
}
