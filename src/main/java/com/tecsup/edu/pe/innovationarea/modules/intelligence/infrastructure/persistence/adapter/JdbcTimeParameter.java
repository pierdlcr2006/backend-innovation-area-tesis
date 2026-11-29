package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.persistence.adapter;

import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

final class JdbcTimeParameter {

    static final int TIMESTAMPTZ = Types.TIMESTAMP_WITH_TIMEZONE;

    private JdbcTimeParameter() {
    }

    static OffsetDateTime timestamptz(Instant value) {
        return value == null ? null : OffsetDateTime.ofInstant(value, ZoneOffset.UTC);
    }
}
