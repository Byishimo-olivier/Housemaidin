package com.example.maidrecruiting.domain.enums;

public enum VerificationStatus {
    PENDING,
    VERIFIED,
    REJECTED;

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}