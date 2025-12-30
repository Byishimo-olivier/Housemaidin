package com.example.maidrecruiting.domain.enums;

public enum JobStatus {
    OPEN("open"),
    CLOSED("closed"),
    DRAFT("draft"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed");

    private final String dbValue;
    JobStatus(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static JobStatus fromString(String s) {
        if (s == null) return null;
        String n = s.trim().toLowerCase();
        for (JobStatus v : values()) {
            if (v.dbValue.equals(n) || v.name().equalsIgnoreCase(n) || v.name().replace("_", "-").equalsIgnoreCase(n)) return v;
        }
        throw new IllegalArgumentException("Invalid job status: " + s);
    }
}
