package com.example.maidrecruiting.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum NotificationType {
    APPLICATION("application"),
    MESSAGE("message"),
    CONTRACT("contract"),
    RATING("rating"),
    VERIFICATION("verification"),
    JOB_MATCH("job_match"),
    SYSTEM("system");

    private final String value;

    NotificationType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static NotificationType fromValue(String v) {
        if (v == null) return null;
        for (NotificationType t : values()) {
            if (t.value.equalsIgnoreCase(v) || t.name().equalsIgnoreCase(v)) return t;
        }
        throw new IllegalArgumentException("Unknown notification type: " + v);
    }
}