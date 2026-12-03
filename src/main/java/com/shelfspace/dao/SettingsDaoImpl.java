package com.shelfspace.dao;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.AppSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

public class SettingsDaoImpl implements SettingsDao {
    private static final Logger logger = LoggerFactory.getLogger(SettingsDaoImpl.class);
    private final DatabaseManager dbManager;

    public SettingsDaoImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public SettingsDaoImpl() {
        this(DatabaseManager.getInstance());
    }

    @Override
    public AppSettings loadSettings() {
        AppSettings settings = new AppSettings();
        String sql = "SELECT setting_key, setting_value FROM app_settings";
        try (Connection conn = dbManager.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                settings.set(rs.getString("setting_key"), rs.getString("setting_value"));
            }
        } catch (SQLException e) {
            logger.error("Error loading app settings: {}", e.getMessage());
        }
        return settings;
    }

    @Override
    public boolean saveSetting(String key, String value) {
        String sql = "MERGE INTO app_settings (setting_key, setting_value) KEY (setting_key) VALUES (?, ?)";
        // Fallback standard upsert for MySQL if MERGE fails
        try (Connection conn = dbManager.getConnection()) {
            boolean isMySql = dbManager.getActiveEngineName().toLowerCase().contains("mysql");
            String query = isMySql ?
                    "INSERT INTO app_settings (setting_key, setting_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)" :
                    "MERGE INTO app_settings (setting_key, setting_value) KEY (setting_key) VALUES (?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, key);
                ps.setString(2, value);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            logger.error("Error saving setting {}={}: {}", key, value, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean saveAll(AppSettings settings) {
        boolean allSuccess = true;
        for (Map.Entry<String, String> entry : settings.getAll().entrySet()) {
            if (!saveSetting(entry.getKey(), entry.getValue())) {
                allSuccess = false;
            }
        }
        return allSuccess;
    }
}
