package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.UserType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserTypeConverter implements AttributeConverter<UserType, String> {
    @Override
    public String convertToDatabaseColumn(UserType attribute) {
        return attribute == null ? null : attribute.name().toLowerCase();
    }

    @Override
    public UserType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : UserType.valueOf(dbData.toUpperCase());
    }
}
