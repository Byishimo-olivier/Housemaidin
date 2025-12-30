package com.example.maidrecruiting.domain.enums;

public enum ContractStatus {
    DRAFT("draft"),
    ACTIVE("active"),
    TERMINATED("terminated"),
    CANCELLED("cancelled");

    private final String dbValue;
    ContractStatus(String dbValue) { this.dbValue = dbValue; }
    public String getDbValue() { return dbValue; }

    public static ContractStatus fromString(String s) {
        if (s == null) return null;
        String n = s.trim().toLowerCase();
        for (ContractStatus v : values()) {
            if (v.dbValue.equals(n) || v.name().equalsIgnoreCase(n)) return v;
        }
        throw new IllegalArgumentException("Invalid contract status: " + s);
    }
}
