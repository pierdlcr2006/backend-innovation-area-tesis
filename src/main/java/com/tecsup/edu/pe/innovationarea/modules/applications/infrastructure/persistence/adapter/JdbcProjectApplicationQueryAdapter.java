package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchProjectApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcProjectApplicationQueryAdapter implements ProjectApplicationQueryPort {

    private static final int MAX_PAGE_SIZE = 100;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectApplicationQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public PagedResult<ProjectApplicationSummaryResult> search(SearchProjectApplicationsQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), MAX_PAGE_SIZE);
        var params = params(query)
                .addValue("limit", size)
                .addValue("offset", page * size);
        String where = whereClause();
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM applications.project_applications app " + where,
                params, Long.class);
        List<ProjectApplicationSummaryResult> content = jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN (
                       SELECT application_id, COUNT(*) AS member_count
                         FROM applications.application_members
                     GROUP BY application_id
                       ) member_counts ON member_counts.application_id = app.id
             LEFT JOIN (
                       SELECT application_id, COUNT(*) AS document_count
                         FROM applications.application_documents
                     GROUP BY application_id
                       ) document_counts ON document_counts.application_id = app.id
                """ + where + """
              ORDER BY app.created_at DESC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, rowNum) -> toSummary(rs));
        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0,
                totalPages == 0 || page + 1 >= totalPages);
    }

    @Override
    public List<ProjectApplicationSummaryResult> findByApplicantUserId(UUID applicantUserId) {
        var query = new SearchProjectApplicationsQuery(null, null, null, null, null, null, null, null, 0, MAX_PAGE_SIZE);
        var params = params(query).addValue("applicantUserId", applicantUserId);
        return jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN (
                       SELECT application_id, COUNT(*) AS member_count
                         FROM applications.application_members
                     GROUP BY application_id
                       ) member_counts ON member_counts.application_id = app.id
             LEFT JOIN (
                       SELECT application_id, COUNT(*) AS document_count
                         FROM applications.application_documents
                     GROUP BY application_id
                       ) document_counts ON document_counts.application_id = app.id
                 WHERE app.applicant_user_id = :applicantUserId
              ORDER BY app.created_at DESC
                """, params, (rs, rowNum) -> toSummary(rs));
    }

    private static String whereClause() {
        return """
                WHERE (:q IS NULL OR LOWER(app.title) LIKE :qLike OR LOWER(app.solution) LIKE :qLike)
                  AND (:status IS NULL OR app.status = :status)
                  AND (:originType IS NULL OR app.origin_type = :originType)
                  AND (:eventEditionId IS NULL OR app.event_edition_id = :eventEditionId)
                  AND (:callId IS NULL OR app.call_id = :callId)
                  AND (:challengeId IS NULL OR app.challenge_id = :challengeId)
                  AND (:campusCode IS NULL OR app.campus_code = :campusCode)
                  AND (:innovationLineCode IS NULL OR app.innovation_line_code = :innovationLineCode)
                """;
    }

    private static MapSqlParameterSource params(SearchProjectApplicationsQuery query) {
        String q = blankToNull(query.q());
        return new MapSqlParameterSource()
                .addValue("q", q)
                .addValue("qLike", q == null ? null : "%" + q.toLowerCase() + "%")
                .addValue("status", normalize(query.status()))
                .addValue("originType", normalize(query.originType()))
                .addValue("eventEditionId", query.eventEditionId())
                .addValue("callId", query.callId())
                .addValue("challengeId", query.challengeId())
                .addValue("campusCode", normalize(query.campusCode()))
                .addValue("innovationLineCode", normalize(query.innovationLineCode()));
    }

    private static ProjectApplicationSummaryResult toSummary(ResultSet rs) throws SQLException {
        return new ProjectApplicationSummaryResult(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("origin_type"),
                rs.getString("status"),
                rs.getObject("event_edition_id", UUID.class),
                rs.getObject("call_id", UUID.class),
                rs.getObject("challenge_id", UUID.class),
                rs.getString("innovation_line_code"),
                rs.getString("campus_code"),
                rs.getString("career_code"),
                rs.getObject("applicant_user_id", UUID.class),
                rs.getObject("teacher_referrer_user_id", UUID.class),
                rs.getInt("member_count"),
                rs.getInt("document_count"),
                rs.getObject("created_at", Instant.class),
                rs.getObject("updated_at", Instant.class),
                rs.getObject("submitted_at", Instant.class)
        );
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase();
    }
}
