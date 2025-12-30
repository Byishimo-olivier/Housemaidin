package com.example.maidrecruiting.domain.converters;

import com.example.maidrecruiting.domain.enums.VerificationStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VerificationStatusConverter implements AttributeConverter<VerificationStatus, String> {

    @Override
    public String convertToDatabaseColumn(VerificationStatus attribute) {
        if (attribute == null) return null;
        // store lowercase string that matches postgres enum labels
        return attribute.toString();
    }

    @Override
    public VerificationStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return VerificationStatus.valueOf(dbData.toUpperCase());
    }
}