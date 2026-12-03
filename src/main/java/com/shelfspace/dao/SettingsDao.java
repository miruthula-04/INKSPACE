package com.shelfspace.dao;

import com.shelfspace.model.AppSettings;

public interface SettingsDao {
    AppSettings loadSettings();
    boolean saveSetting(String key, String value);
    boolean saveAll(AppSettings settings);
}
