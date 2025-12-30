package com.example.maidrecruiting.domain.converter;

import com.example.maidrecruiting.domain.enums.ContractStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.sql.SQLException;

@Converter(autoApply = true)
public class ContractStatusConverter implements AttributeConverter<ContractStatus, Object> {
    @Override
    public Object convertToDatabaseColumn(ContractStatus attribute) {
        if (attribute == null) return null;
        PGobject pg = new PGobject();
        try {
            pg.setType("contract_status");
            pg.setValue(attribute.getDbValue());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return pg;
    }

    @Override
    public ContractStatus convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        if (dbData instanceof PGobject) {
            return ContractStatus.fromString(((PGobject) dbData).getValue());
        }
        return ContractStatus.fromString(dbData.toString());
    }
}
