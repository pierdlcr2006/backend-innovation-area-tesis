package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.team;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectTeamCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTeamCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectTeamCandidateQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JdbcProjectTeamCandidateQueryAdapter implements ProjectTeamCandidateQueryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "campusCode", "createdAt", "updatedAt", "memberCount");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectTeamCandidateQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PagedResult<ProjectTeamCandidateResult> search(SearchProjectTeamCandidatesQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), 100);
        int offset = page * size;

        var params = new MapSqlParameterSource()
                .addValue("projectId", query.projectId())
                .addValue("limit", size)
                .addValue("offset", offset);

        String where = buildWhere(query, params);
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM teams.teams t " + where, params, Long.class);
        var content = jdbcTemplate.query("""
                        SELECT t.id,
                               t.name,
                               t.description,
                               t.campus_code,
                               t.status,
                               t.tags,
                               t.created_at,
                               t.updated_at,
                               (
                                   SELECT COUNT(1)
                                     FROM teams.team_members tm
                                    WHERE tm.team_id = t.id
                                      AND tm.active = true
                               ) AS member_count
                          FROM teams.teams t
                        """ + where + orderBy(query.sort()) + " LIMIT :limit OFFSET :offset",
                params,
                (rs, rowNum) -> mapCandidate(rs)
        );

        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0, page >= Math.max(totalPages - 1, 0));
    }

    private String buildWhere(SearchProjectTeamCandidatesQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder("""
                 WHERE t.deleted = false
                   AND t.status = 'ACTIVE'
                   AND NOT EXISTS (
                       SELECT 1
                         FROM teams.team_projects tp
                        WHERE tp.team_id = t.id
                          AND tp.project_id = :projectId
                          AND tp.active = true
                   )
                """);

        if (hasText(query.search())) {
            where.append("""
                       AND (
                           LOWER(t.name) LIKE :search
                           OR LOWER(COALESCE(t.description, '')) LIKE :search
                       )
                    """);
            params.addValue("search", "%" + query.search().trim().toLowerCase() + "%");
        }
        if (hasText(query.campusCode())) {
            where.append(" AND t.campus_code = :campusCode");
            params.addValue("campusCode", query.campusCode().trim().toUpperCase());
        }
        if (hasText(query.tag())) {
            where.append(" AND LOWER(COALESCE(t.tags, '')) LIKE :tag");
            params.addValue("tag", "%" + query.tag().trim().toLowerCase() + "%");
        }
        return where.toString();
    }

    private String orderBy(String sortValue) {
        String field = "updatedAt";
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
        return " ORDER BY " + columnFor(field) + " " + direction + ", t.id ASC";
    }

    private String columnFor(String field) {
        return switch (field) {
            case "name" -> "LOWER(t.name)";
            case "campusCode" -> "t.campus_code";
            case "createdAt" -> "t.created_at";
            case "memberCount" -> "member_count";
            default -> "t.updated_at";
        };
    }

    private ProjectTeamCandidateResult mapCandidate(ResultSet rs) throws SQLException {
        return new ProjectTeamCandidateResult(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("campus_code"),
                rs.getString("status"),
                rs.getLong("member_count"),
                tagsToSet(rs.getString("tags")),
                instant(rs, "created_at"),
                instant(rs, "updated_at")
        );
    }

    private Set<String> tagsToSet(String tags) {
        if (tags == null || tags.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
