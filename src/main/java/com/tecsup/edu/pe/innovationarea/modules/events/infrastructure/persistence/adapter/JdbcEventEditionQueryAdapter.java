package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchEventEditionsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class JdbcEventEditionQueryAdapter implements EventEditionQueryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("startDate", "endDate", "year", "status", "eventName", "eventType", "createdAt");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcEventEditionQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PagedResult<EventEditionSummaryResult> search(SearchEventEditionsQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), 100);
        int offset = page * size;

        var params = new MapSqlParameterSource()
                .addValue("limit", size)
                .addValue("offset", offset);

        String where = buildWhere(query, params);
        Long total = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                  FROM events.event_editions ee
                  JOIN events.innovation_events ev ON ev.id = ee.event_id
                """ + where, params, Long.class);

        var content = jdbcTemplate.query("""
                        SELECT ee.id,
                               ee.name,
                               ee.event_year,
                               ee.period,
                               ee.start_date,
                               ee.end_date,
                               ee.status,
                               ee.created_by,
                               ee.updated_by,
                               ee.created_at,
                               ee.updated_at,
                               ev.id AS event_id,
                               ev.event_type,
                               ev.name AS event_name,
                               ev.active AS event_active
                          FROM events.event_editions ee
                          JOIN events.innovation_events ev ON ev.id = ee.event_id
                        """ + where + orderBy(query.sort()) + " LIMIT :limit OFFSET :offset",
                params,
                (rs, rowNum) -> mapEdition(rs)
        );

        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0, page >= Math.max(totalPages - 1, 0));
    }

    private String buildWhere(SearchEventEditionsQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");

        if (query.eventId() != null) {
            where.append(" AND ee.event_id = :eventId");
            params.addValue("eventId", query.eventId());
        }
        if (hasText(query.eventType())) {
            where.append(" AND ev.event_type = :eventType");
            params.addValue("eventType", query.eventType().trim().toUpperCase());
        }
        if (hasText(query.status())) {
            where.append(" AND ee.status = :status");
            params.addValue("status", query.status().trim().toUpperCase());
        } else if (query.activeOnly()) {
            where.append(" AND ee.status = 'OPEN' AND ev.active = true");
        }
        if (hasText(query.period())) {
            where.append(" AND ee.period = :period");
            params.addValue("period", query.period().trim().toUpperCase());
        }
        if (query.year() != null) {
            where.append(" AND ee.event_year = :year");
            params.addValue("year", query.year());
        }
        if (!query.includePast()) {
            where.append(" AND ee.end_date >= CURRENT_DATE");
        }
        if (query.fromDate() != null) {
            where.append(" AND ee.end_date >= :fromDate");
            params.addValue("fromDate", query.fromDate());
        }
        if (query.toDate() != null) {
            where.append(" AND ee.start_date <= :toDate");
            params.addValue("toDate", query.toDate());
        }
        if (hasText(query.search())) {
            where.append(' ').append("""
                    AND (
                        LOWER(ee.name) LIKE :search
                        OR LOWER(ev.name) LIKE :search
                        OR LOWER(ev.event_type) LIKE :search
                    )
                    """);
            params.addValue("search", "%" + query.search().trim().toLowerCase() + "%");
        }
        return where.toString();
    }

    private String orderBy(String sortValue) {
        String field = "startDate";
        String direction = "DESC";
        if (hasText(sortValue)) {
            String[] parts = sortValue.split(",");
            String requestedField = parts[0].trim();
            if (ALLOWED_SORT_FIELDS.contains(requestedField)) {
                field = requestedField;
            }
            if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())) {
                direction = "ASC";
            }
        }
        return " ORDER BY " + columnFor(field) + " " + direction + ", ee.id ASC";
    }

    private String columnFor(String field) {
        return switch (field) {
            case "endDate" -> "ee.end_date";
            case "year" -> "ee.event_year";
            case "status" -> "ee.status";
            case "eventName" -> "LOWER(ev.name)";
            case "eventType" -> "ev.event_type";
            case "createdAt" -> "ee.created_at";
            default -> "ee.start_date";
        };
    }

    private EventEditionSummaryResult mapEdition(ResultSet rs) throws SQLException {
        return new EventEditionSummaryResult(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getInt("event_year"),
                rs.getString("period"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getString("status"),
                new EventEditionEventResult(
                        rs.getObject("event_id", UUID.class),
                        rs.getString("event_type"),
                        rs.getString("event_name"),
                        rs.getBoolean("event_active")
                ),
                rs.getObject("created_by", UUID.class),
                rs.getObject("updated_by", UUID.class),
                instant(rs, "created_at"),
                instant(rs, "updated_at")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
