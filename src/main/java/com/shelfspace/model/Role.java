package com.shelfspace.model;

public enum Role {
    ADMIN("Administrator"),
    LIBRARIAN("Librarian");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Role fromString(String roleStr) {
        if (roleStr == null) return LIBRARIAN;
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return LIBRARIAN;
        }
    }
}
