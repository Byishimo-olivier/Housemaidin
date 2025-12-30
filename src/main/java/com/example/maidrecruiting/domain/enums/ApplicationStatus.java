package com.example.maidrecruiting.domain.enums;

public enum ApplicationStatus {
    PENDING("pending"),
    ACCEPTED("accepted"),
    REJECTED("rejected");

    private final String dbValue;
    ApplicationStatus(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static ApplicationStatus fromString(String s) {
        if (s == null) return null;
        String n = s.trim().toLowerCase();
        for (ApplicationStatus v : values()) {
            if (v.dbValue.equals(n) || v.name().equalsIgnoreCase(n)) return v;
        }
        throw new IllegalArgumentException("Invalid application status: " + s);
    }
}