package com.example.maidrecruiting.domain.type;

import org.hibernate.type.EnumType;

public class PostgreSQLEnumType extends EnumType {
    @Override
    public void setParameterValues(java.util.Properties parameters) {
        parameters.setProperty("sql_type", "VARCHAR");
        super.setParameterValues(parameters);
    }
}
