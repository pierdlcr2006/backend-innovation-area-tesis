package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamInvitationCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationCandidateQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;

@Component
public class JdbcTeamInvitationCandidateQueryAdapter implements TeamInvitationCandidateQueryPort {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("fullName", "email", "userType", "campusCode", "careerCode", "areaCode");

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcTeamInvitationCandidateQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PagedResult<TeamInvitationCandidateResult> search(SearchTeamInvitationCandidatesQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), 100);
        int offset = page * size;

        var params = new MapSqlParameterSource()
                .addValue("teamId", query.teamId())
                .addValue("limit", size)
                .addValue("offset", offset);

        String where = buildWhere(query, params);
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(1) FROM auth.users u " + where, params, Long.class);
        var content = jdbcTemplate.query("""
                        SELECT u.id,
                               u.full_name,
                               u.email,
                               u.user_type,
                               u.campus_code,
                               u.career_code,
                               u.area_code,
                               u.photo_url
                          FROM auth.users u
                        """ + where + orderBy(query.sort()) + " LIMIT :limit OFFSET :offset",
                params,
                (rs, rowNum) -> mapCandidate(rs)
        );

        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0, page >= Math.max(totalPages - 1, 0));
    }

    private String buildWhere(SearchTeamInvitationCandidatesQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder("""
                 WHERE u.status = 'ACTIVE'
                   AND NOT EXISTS (
                       SELECT 1
                         FROM teams.team_members tm
                        WHERE tm.team_id = :teamId
                          AND tm.user_id = u.id
                          AND tm.active = true
                   )
                   AND NOT EXISTS (
                       SELECT 1
                         FROM teams.team_invitations ti
                        WHERE ti.team_id = :teamId
                          AND ti.invited_user_id = u.id
                          AND ti.status = 'PENDING'
                   )
                """);

        if (hasText(query.search())) {
            where.append("""
                       AND (
                           LOWER(u.full_name) LIKE :search
                           OR LOWER(u.email) LIKE :search
                       )
                    """);
            params.addValue("search", "%" + query.search().trim().toLowerCase() + "%");
        }
        if (hasText(query.userType())) {
            where.append(" AND u.user_type = :userType");
            params.addValue("userType", query.userType().trim().toUpperCase());
        }
        if (hasText(query.campusCode())) {
            where.append(" AND u.campus_code = :campusCode");
            params.addValue("campusCode", query.campusCode().trim().toUpperCase());
        }
        if (hasText(query.careerCode())) {
            where.append(" AND u.career_code = :careerCode");
            params.addValue("careerCode", query.careerCode().trim().toUpperCase());
        }
        if (hasText(query.areaCode())) {
            where.append(" AND u.area_code = :areaCode");
            params.addValue("areaCode", query.areaCode().trim().toUpperCase());
        }
        return where.toString();
    }

    private String orderBy(String sortValue) {
        String field = "fullName";
        String direction = "ASC";
        if (hasText(sortValue)) {
            String[] parts = sortValue.split(",");
            String requestedField = parts[0].trim();
            if (ALLOWED_SORT_FIELDS.contains(requestedField)) {
                field = requestedField;
            }
            if (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())) {
                direction = "DESC";
            }
        }
        return " ORDER BY " + columnFor(field) + " " + direction + ", u.id ASC";
    }

    private String columnFor(String field) {
        return switch (field) {
            case "email" -> "u.email";
            case "userType" -> "u.user_type";
            case "campusCode" -> "u.campus_code";
            case "careerCode" -> "u.career_code";
            case "areaCode" -> "u.area_code";
            default -> "u.full_name";
        };
    }

    private TeamInvitationCandidateResult mapCandidate(ResultSet rs) throws SQLException {
        return new TeamInvitationCandidateResult(
                rs.getObject("id", UUID.class),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("user_type"),
                rs.getString("campus_code"),
                rs.getString("career_code"),
                rs.getString("area_code"),
                rs.getString("photo_url")
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
