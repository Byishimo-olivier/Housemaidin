package com.example.maidrecruiting.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Availability {
    FULL_TIME("full-time"),
    PART_TIME("part-time"),
    FLEXIBLE("flexible");

    private final String value;

    Availability(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static Availability fromValue(String v) {
        if (v == null) return null;
        for (Availability a : values()) {
            if (a.value.equalsIgnoreCase(v) || a.name().equalsIgnoreCase(v) || a.name().replace('_', '-').equalsIgnoreCase(v)) return a;
        }
        throw new IllegalArgumentException("Unknown availability value: " + v);
    }
}
