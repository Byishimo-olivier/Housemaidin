package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.ApplicationStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

@Converter(autoApply = true)
public class ApplicationStatusConverter implements AttributeConverter<ApplicationStatus, Object> {
    @Override
    public Object convertToDatabaseColumn(ApplicationStatus attribute) {
        if (attribute == null) return null;
        PGobject pg = new PGobject();
        try {
            pg.setType("application_status");
            pg.setValue(attribute.getDbValue());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return pg;
    }

    @Override
    public ApplicationStatus convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        if (dbData instanceof PGobject) {
            return ApplicationStatus.fromString(((PGobject) dbData).getValue());
        }
        return ApplicationStatus.fromString(dbData.toString());
    }
}
