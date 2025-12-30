package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.JobStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

@Converter(autoApply = true)
public class JobStatusConverter implements AttributeConverter<JobStatus, Object> {
    @Override
    public Object convertToDatabaseColumn(JobStatus attribute) {
        if (attribute == null) return null;
        PGobject pg = new PGobject();
        try {
            pg.setType("job_status");
            pg.setValue(attribute.getDbValue());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return pg;
    }

    @Override
    public JobStatus convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        if (dbData instanceof PGobject) {
            return JobStatus.fromString(((PGobject) dbData).getValue());
        }
        return JobStatus.fromString(dbData.toString());
    }
}
