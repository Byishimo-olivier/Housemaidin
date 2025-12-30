package com.example.maidrecruiting.domain.enums;

public enum SalaryType {
    HOURLY("hourly"),
    DAILY("daily"),
    MONTHLY("monthly");

    private final String dbValue;
    SalaryType(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static SalaryType fromString(String s) {
        if (s == null) return null;
        String normalized = s.trim().toLowerCase();
        for (SalaryType t : values()) {
            if (t.dbValue.equals(normalized) || t.name().equalsIgnoreCase(normalized)) return t;
        }
        throw new IllegalArgumentException("Invalid salary type: " + s);
    }
}
