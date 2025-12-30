package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.SalaryType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

@Converter(autoApply = true)
public class SalaryTypeConverter implements AttributeConverter<SalaryType, Object> {
    @Override
    public Object convertToDatabaseColumn(SalaryType attribute) {
        if (attribute == null) return null;
        PGobject pg = new PGobject();
        try {
            pg.setType("salary_type");
            pg.setValue(attribute.getDbValue());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return pg;
    }

    @Override
    public SalaryType convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        if (dbData instanceof PGobject) {
            return SalaryType.fromString(((PGobject) dbData).getValue());
        }
        return SalaryType.fromString(dbData.toString());
    }
}
