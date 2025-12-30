package com.example.maidrecruiting.domain.enums;

public enum JobType {
    FULL_TIME("full-time"),
    PART_TIME("part-time"),
    TEMPORARY("temporary");

    private final String dbValue;
    JobType(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static JobType fromString(String s) {
        if (s == null) return null;
        String normalized = s.trim().toLowerCase();
        for (JobType t : values()) {
            if (t.dbValue.equals(normalized) || t.name().replace("_", "-").equalsIgnoreCase(normalized) || t.name().equalsIgnoreCase(normalized)) return t;
        }
        throw new IllegalArgumentException("Invalid job type: " + s);
    }
}
