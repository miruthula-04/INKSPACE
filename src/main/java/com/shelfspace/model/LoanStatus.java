package com.shelfspace.model;

public enum LoanStatus {
    ISSUED("Issued"),
    RETURNED("Returned"),
    OVERDUE("Overdue");

    private final String displayName;

    LoanStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static LoanStatus fromString(String statusStr) {
        if (statusStr == null) return ISSUED;
        try {
            return LoanStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ISSUED;
        }
    }
}
