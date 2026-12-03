package com.shelfspace.service;

import com.shelfspace.dao.AuditDao;
import com.shelfspace.dao.AuditDaoImpl;
import com.shelfspace.dao.SettingsDao;
import com.shelfspace.dao.SettingsDaoImpl;
import com.shelfspace.model.AppSettings;
import com.shelfspace.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class SettingsService {
    private static final Logger logger = LoggerFactory.getLogger(SettingsService.class);
    private final SettingsDao settingsDao;
    private final AuditDao auditDao;

    public SettingsService(SettingsDao settingsDao, AuditDao auditDao) {
        this.settingsDao = settingsDao;
        this.auditDao = auditDao;
    }

    public SettingsService() {
        this(new SettingsDaoImpl(), new AuditDaoImpl());
    }

    public AppSettings getSettings() {
        return settingsDao.loadSettings();
    }

    public boolean saveSettings(AppSettings settings, Integer currentUserId) {
        if (settings == null) throw new IllegalArgumentException("Settings cannot be null.");

        if (settings.getLoanDurationDays() <= 0) {
            throw new IllegalArgumentException("Loan duration must be at least 1 day.");
        }
        if (settings.getMaxLoansPerMember() <= 0) {
            throw new IllegalArgumentException("Maximum active loans per member must be at least 1.");
        }
        if (settings.getFinePerDay().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Fine rate cannot be negative.");
        }
        if (settings.getGracePeriodDays() < 0) {
            throw new IllegalArgumentException("Grace period days cannot be negative.");
        }

        boolean ok = settingsDao.saveAll(settings);
        if (ok) {
            auditDao.insert(new AuditLog(currentUserId, "UPDATE_SETTINGS", "SETTINGS", "GLOBAL",
                    "Updated library business rules and contact parameters"));
            logger.info("Application settings successfully updated.");
        }
        return ok;
    }
}
