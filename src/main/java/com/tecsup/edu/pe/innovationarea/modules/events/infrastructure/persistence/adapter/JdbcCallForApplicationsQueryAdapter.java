package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query.SearchCallsForApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventUserSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Component
public class JdbcCallForApplicationsQueryAdapter implements CallForApplicationsQueryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "startDate", "endDate", "status", "title", "year", "period", "eventName", "eventType", "createdAt", "updatedAt"
    );

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcCallForApplicationsQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PagedResult<CallForApplicationsSummaryResult> search(SearchCallsForApplicationsQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), 100);
        int offset = page * size;

        var params = new MapSqlParameterSource()
                .addValue("limit", size)
                .addValue("offset", offset);

        String where = buildWhere(query, params);
        Long total = jdbcTemplate.queryForObject("""
                SELECT COUNT(1)
                  FROM events.calls_for_applications c
                  JOIN events.event_editions edition ON edition.id = c.edition_id
                  JOIN events.innovation_events event ON event.id = edition.event_id
                  LEFT JOIN auth.users creator ON creator.id = c.created_by
                  LEFT JOIN auth.users updater ON updater.id = c.updated_by
                """ + where, params, Long.class);

        var content = jdbcTemplate.query("""
                        SELECT c.id,
                               c.edition_id,
                               c.title,
                               c.description,
                               c.start_date,
                               c.end_date,
                               c.status,
                               c.rules_text,
                               c.requirements_text,
                               c.max_team_size,
                               c.created_by,
                               c.updated_by,
                               c.created_at,
                               c.updated_at,
                               creator.id AS creator_id,
                               creator.full_name AS creator_full_name,
                               creator.email AS creator_email,
                               creator.user_type AS creator_user_type,
                               creator.campus_code AS creator_campus_code,
                               creator.photo_url AS creator_photo_url,
                               updater.id AS updater_id,
                               updater.full_name AS updater_full_name,
                               updater.email AS updater_email,
                               updater.user_type AS updater_user_type,
                               updater.campus_code AS updater_campus_code,
                               updater.photo_url AS updater_photo_url,
                               edition.id AS parent_edition_id,
                               edition.name AS edition_name,
                               edition.event_year,
                               edition.period,
                               edition.start_date AS edition_start_date,
                               edition.end_date AS edition_end_date,
                               edition.status AS edition_status,
                               edition.created_by AS edition_created_by,
                               edition.updated_by AS edition_updated_by,
                               edition.created_at AS edition_created_at,
                               edition.updated_at AS edition_updated_at,
                               event.id AS event_id,
                               event.event_type,
                               event.name AS event_name,
                               event.active AS event_active
                          FROM events.calls_for_applications c
                          JOIN events.event_editions edition ON edition.id = c.edition_id
                          JOIN events.innovation_events event ON event.id = edition.event_id
                          LEFT JOIN auth.users creator ON creator.id = c.created_by
                          LEFT JOIN auth.users updater ON updater.id = c.updated_by
                        """ + where + orderBy(query.sort()) + " LIMIT :limit OFFSET :offset",
                params,
                (rs, rowNum) -> mapCall(rs)
        );

        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0, page >= Math.max(totalPages - 1, 0));
    }

    private String buildWhere(SearchCallsForApplicationsQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        if (query.eventId() != null) {
            where.append(" AND event.id = :eventId");
            params.addValue("eventId", query.eventId());
        }
        if (query.editionId() != null) {
            where.append(" AND c.edition_id = :editionId");
            params.addValue("editionId", query.editionId());
        }
        if (hasText(query.eventType())) {
            where.append(" AND event.event_type = :eventType");
            params.addValue("eventType", query.eventType().trim().toUpperCase());
        }
        if (hasText(query.status())) {
            where.append(" AND c.status = :status");
            params.addValue("status", query.status().trim().toUpperCase());
        }
        if (hasText(query.period())) {
            where.append(" AND edition.period = :period");
            params.addValue("period", query.period().trim().toUpperCase());
        }
        if (query.year() != null) {
            where.append(" AND edition.event_year = :year");
            params.addValue("year", query.year());
        }
        if (query.activeOnly()) {
            where.append(" AND event.active = TRUE AND edition.status = 'OPEN' AND c.status = 'OPEN'");
            where.append(" AND CURRENT_DATE BETWEEN c.start_date AND c.end_date");
        }
        if (!query.includePast()) {
            where.append(" AND c.end_date >= CURRENT_DATE");
        }
        if (query.fromDate() != null) {
            where.append(" AND c.end_date >= :fromDate");
            params.addValue("fromDate", query.fromDate());
        }
        if (query.toDate() != null) {
            where.append(" AND c.start_date <= :toDate");
            params.addValue("toDate", query.toDate());
        }
        if (hasText(query.search())) {
            where.append(' ').append("""
                    AND (
                        LOWER(c.title) LIKE :search
                        OR LOWER(COALESCE(c.description, '')) LIKE :search
                        OR LOWER(edition.name) LIKE :search
                        OR LOWER(event.name) LIKE :search
                        OR LOWER(event.event_type) LIKE :search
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
        return " ORDER BY " + columnFor(field) + " " + direction + ", c.id ASC";
    }

    private String columnFor(String field) {
        return switch (field) {
            case "endDate" -> "c.end_date";
            case "status" -> "c.status";
            case "title" -> "LOWER(c.title)";
            case "year" -> "edition.event_year";
            case "period" -> "edition.period";
            case "eventName" -> "LOWER(event.name)";
            case "eventType" -> "event.event_type";
            case "createdAt" -> "c.created_at";
            case "updatedAt" -> "c.updated_at";
            default -> "c.start_date";
        };
    }

    private CallForApplicationsSummaryResult mapCall(ResultSet rs) throws SQLException {
        return new CallForApplicationsSummaryResult(
                rs.getObject("id", UUID.class),
                rs.getObject("edition_id", UUID.class),
                rs.getString("title"),
                rs.getString("description"),
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate(),
                rs.getString("status"),
                rs.getString("rules_text"),
                rs.getString("requirements_text"),
                (Integer) rs.getObject("max_team_size"),
                mapEdition(rs),
                rs.getObject("created_by", UUID.class),
                mapUser(rs, "creator"),
                rs.getObject("updated_by", UUID.class),
                mapUser(rs, "updater"),
                instant(rs, "created_at"),
                instant(rs, "updated_at")
        );
    }

    private EventEditionSummaryResult mapEdition(ResultSet rs) throws SQLException {
        return new EventEditionSummaryResult(
                rs.getObject("parent_edition_id", UUID.class),
                rs.getString("edition_name"),
                rs.getInt("event_year"),
                rs.getString("period"),
                rs.getDate("edition_start_date").toLocalDate(),
                rs.getDate("edition_end_date").toLocalDate(),
                rs.getString("edition_status"),
                new EventEditionEventResult(
                        rs.getObject("event_id", UUID.class),
                        rs.getString("event_type"),
                        rs.getString("event_name"),
                        rs.getBoolean("event_active")
                ),
                rs.getObject("edition_created_by", UUID.class),
                rs.getObject("edition_updated_by", UUID.class),
                instant(rs, "edition_created_at"),
                instant(rs, "edition_updated_at")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private EventUserSummaryResult mapUser(ResultSet rs, String prefix) throws SQLException {
        UUID id = rs.getObject(prefix + "_id", UUID.class);
        if (id == null) {
            return null;
        }
        return new EventUserSummaryResult(
                id,
                rs.getString(prefix + "_full_name"),
                rs.getString(prefix + "_email"),
                rs.getString(prefix + "_user_type"),
                rs.getString(prefix + "_campus_code"),
                rs.getString(prefix + "_photo_url")
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
