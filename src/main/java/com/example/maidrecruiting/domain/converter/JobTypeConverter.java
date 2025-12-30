package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.JobType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

@Converter(autoApply = true)
public class JobTypeConverter implements AttributeConverter<JobType, Object> {
    @Override
    public Object convertToDatabaseColumn(JobType attribute) {
        if (attribute == null) return null;
        PGobject pg = new PGobject();
        try {
            pg.setType("job_type");
            pg.setValue(attribute.getDbValue());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return pg;
    }

    @Override
    public JobType convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        if (dbData instanceof PGobject) {
            return JobType.fromString(((PGobject) dbData).getValue());
        }
        return JobType.fromString(dbData.toString());
    }
}
