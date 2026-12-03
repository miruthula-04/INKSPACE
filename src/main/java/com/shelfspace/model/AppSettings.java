package com.shelfspace.model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class AppSettings {
    public static final String KEY_LIBRARY_NAME = "library_name";
    public static final String KEY_LOAN_DURATION_DAYS = "loan_duration_days";
    public static final String KEY_MAX_LOANS_PER_MEMBER = "max_loans_per_member";
    public static final String KEY_FINE_PER_DAY = "fine_per_day";
    public static final String KEY_GRACE_PERIOD_DAYS = "grace_period_days";
    public static final String KEY_CONTACT_EMAIL = "contact_email";
    public static final String KEY_CONTACT_PHONE = "contact_phone";

    private final Map<String, String> values = new HashMap<>();

    public AppSettings() {
        // Defaults
        values.put(KEY_LIBRARY_NAME, "Oakridge Academic Library");
        values.put(KEY_LOAN_DURATION_DAYS, "14");
        values.put(KEY_MAX_LOANS_PER_MEMBER, "5");
        values.put(KEY_FINE_PER_DAY, "1.50");
        values.put(KEY_GRACE_PERIOD_DAYS, "2");
        values.put(KEY_CONTACT_EMAIL, "library@oakridge.edu");
        values.put(KEY_CONTACT_PHONE, "+1 (555) 382-9900");
    }

    public void set(String key, String value) {
        if (key != null && value != null) {
            values.put(key, value);
        }
    }

    public String get(String key) {
        return values.get(key);
    }

    public String get(String key, String defaultValue) {
        return values.getOrDefault(key, defaultValue);
    }

    public String getLibraryName() {
        return get(KEY_LIBRARY_NAME, "Oakridge Academic Library");
    }

    public int getLoanDurationDays() {
        try {
            return Integer.parseInt(get(KEY_LOAN_DURATION_DAYS, "14"));
        } catch (NumberFormatException e) {
            return 14;
        }
    }

    public int getMaxLoansPerMember() {
        try {
            return Integer.parseInt(get(KEY_MAX_LOANS_PER_MEMBER, "5"));
        } catch (NumberFormatException e) {
            return 5;
        }
    }

    public BigDecimal getFinePerDay() {
        try {
            return new BigDecimal(get(KEY_FINE_PER_DAY, "1.50"));
        } catch (Exception e) {
            return new BigDecimal("1.50");
        }
    }

    public int getGracePeriodDays() {
        try {
            return Integer.parseInt(get(KEY_GRACE_PERIOD_DAYS, "2"));
        } catch (NumberFormatException e) {
            return 2;
        }
    }

    public String getContactEmail() {
        return get(KEY_CONTACT_EMAIL, "library@oakridge.edu");
    }

    public String getContactPhone() {
        return get(KEY_CONTACT_PHONE, "+1 (555) 382-9900");
    }

    public Map<String, String> getAll() {
        return new HashMap<>(values);
    }
}
