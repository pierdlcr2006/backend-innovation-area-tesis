package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyReferralsQuery;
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
import java.util.Optional;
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
        var params = new MapSqlParameterSource()
                .addValue("limit", size)
                .addValue("offset", page * size);
        String where = whereClause(query, params);
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM applications.project_applications app " + where,
                params, Long.class);
        List<ProjectApplicationSummaryResult> content = jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       event.name AS event_name, edition.name AS edition_name,
                       call.title AS call_title, challenge.title AS challenge_title,
                       CONCAT_WS(' ', applicant.first_name, applicant.last_name) AS applicant_name,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       (SELECT team_id FROM teams.application_teams WHERE application_id = app.id) AS team_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN events.event_editions edition ON edition.id = app.event_edition_id
             LEFT JOIN events.innovation_events event ON event.id = edition.event_id
             LEFT JOIN events.calls_for_applications call ON call.id = app.call_id
             LEFT JOIN events.challenges challenge ON challenge.id = app.challenge_id
             LEFT JOIN auth.users applicant ON applicant.id = app.applicant_user_id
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
        var params = new MapSqlParameterSource().addValue("applicantUserId", applicantUserId);
        return jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       event.name AS event_name, edition.name AS edition_name,
                       call.title AS call_title, challenge.title AS challenge_title,
                       CONCAT_WS(' ', applicant.first_name, applicant.last_name) AS applicant_name,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       (SELECT team_id FROM teams.application_teams WHERE application_id = app.id) AS team_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN events.event_editions edition ON edition.id = app.event_edition_id
             LEFT JOIN events.innovation_events event ON event.id = edition.event_id
             LEFT JOIN events.calls_for_applications call ON call.id = app.call_id
             LEFT JOIN events.challenges challenge ON challenge.id = app.challenge_id
             LEFT JOIN auth.users applicant ON applicant.id = app.applicant_user_id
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

    @Override
    public PagedResult<ProjectApplicationSummaryResult> findHistoryByApplicantUserId(GetMyApplicationHistoryQuery query) {
        return findOwnedHistory(query.applicantUserId(), query.status(), query.page(), query.size(), false);
    }

    @Override
    public PagedResult<ProjectApplicationSummaryResult> findReferralsByTeacherUserId(GetMyReferralsQuery query) {
        return findOwnedHistory(query.teacherUserId(), query.status(), query.page(), query.size(), true);
    }

    private PagedResult<ProjectApplicationSummaryResult> findOwnedHistory(UUID userId, String status,
                                                                          int requestedPage, int requestedSize,
                                                                          boolean referrals) {
        int page = Math.max(requestedPage, 0);
        int size = Math.min(Math.max(requestedSize, 1), MAX_PAGE_SIZE);
        var params = new MapSqlParameterSource()
                .addValue("ownerUserId", userId)
                .addValue("status", status)
                .addValue("limit", size)
                .addValue("offset", page * size);
        String ownerFilter = referrals
                ? "app.origin_type = 'TEACHER_REFERRAL' AND app.teacher_referrer_user_id = :ownerUserId"
                : "app.applicant_user_id = :ownerUserId";
        String statusFilter = status == null ? "" : " AND app.status = :status";
        String ownerWhere = " WHERE " + ownerFilter + statusFilter + System.lineSeparator();
        Long total = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                  FROM applications.project_applications app
                """ + ownerWhere, params, Long.class);
        List<ProjectApplicationSummaryResult> content = jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       event.name AS event_name, edition.name AS edition_name,
                       call.title AS call_title, challenge.title AS challenge_title,
                       CONCAT_WS(' ', applicant.first_name, applicant.last_name) AS applicant_name,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       (SELECT team_id FROM teams.application_teams WHERE application_id = app.id) AS team_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN events.event_editions edition ON edition.id = app.event_edition_id
             LEFT JOIN events.innovation_events event ON event.id = edition.event_id
             LEFT JOIN events.calls_for_applications call ON call.id = app.call_id
             LEFT JOIN events.challenges challenge ON challenge.id = app.challenge_id
             LEFT JOIN auth.users applicant ON applicant.id = app.applicant_user_id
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
                """ + ownerWhere + """
              ORDER BY COALESCE(app.submitted_at, app.created_at) DESC, app.created_at DESC
                 LIMIT :limit OFFSET :offset
                """, params, (rs, rowNum) -> toSummary(rs));
        long totalElements = total == null ? 0 : total;
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PagedResult<>(content, page, size, totalElements, totalPages, page == 0,
                totalPages == 0 || page + 1 >= totalPages);
    }

    @Override
    public Optional<ProjectApplicationSummaryResult> findByApplicantUserIdAndEventEditionId(UUID applicantUserId, UUID eventEditionId) {
        var params = new MapSqlParameterSource()
                .addValue("applicantUserId", applicantUserId)
                .addValue("eventEditionId", eventEditionId);
        var results = jdbcTemplate.query("""
                SELECT app.id, app.title, app.origin_type, app.status,
                       event.name AS event_name, edition.name AS edition_name,
                       call.title AS call_title, challenge.title AS challenge_title,
                       CONCAT_WS(' ', applicant.first_name, applicant.last_name) AS applicant_name,
                       app.event_edition_id, app.call_id, app.challenge_id,
                       app.innovation_line_code, app.campus_code, app.career_code,
                       app.applicant_user_id, app.teacher_referrer_user_id,
                       (SELECT team_id FROM teams.application_teams WHERE application_id = app.id) AS team_id,
                       COALESCE(member_counts.member_count, 0) AS member_count,
                       COALESCE(document_counts.document_count, 0) AS document_count,
                       app.created_at, app.updated_at, app.submitted_at
                  FROM applications.project_applications app
             LEFT JOIN events.event_editions edition ON edition.id = app.event_edition_id
             LEFT JOIN events.innovation_events event ON event.id = edition.event_id
             LEFT JOIN events.calls_for_applications call ON call.id = app.call_id
             LEFT JOIN events.challenges challenge ON challenge.id = app.challenge_id
             LEFT JOIN auth.users applicant ON applicant.id = app.applicant_user_id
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
                   AND app.event_edition_id = :eventEditionId
              ORDER BY app.created_at DESC
                 LIMIT 1
                """, params, (rs, rowNum) -> toSummary(rs));
        return results.stream().findFirst();
    }

    private static String whereClause(SearchProjectApplicationsQuery query, MapSqlParameterSource params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");

        String q = blankToNull(query.q());
        if (q != null) {
            where.append("""
                     AND (LOWER(app.title) LIKE :qLike
                       OR LOWER(app.solution) LIKE :qLike
                       OR EXISTS (SELECT 1 FROM auth.users applicant_search
                                   WHERE applicant_search.id = app.applicant_user_id
                                     AND LOWER(CONCAT_WS(' ', applicant_search.first_name, applicant_search.last_name)) LIKE :qLike))
                    """);
            params.addValue("qLike", "%" + q.toLowerCase() + "%");
        }

        appendTextFilter(where, params, "status", "app.status", normalize(query.status()));
        appendTextFilter(where, params, "originType", "app.origin_type", normalize(query.originType()));
        appendUuidFilter(where, params, "eventEditionId", "app.event_edition_id", query.eventEditionId());
        appendUuidFilter(where, params, "callId", "app.call_id", query.callId());
        appendUuidFilter(where, params, "challengeId", "app.challenge_id", query.challengeId());
        appendTextFilter(where, params, "campusCode", "app.campus_code", normalize(query.campusCode()));
        appendTextFilter(where, params, "innovationLineCode", "app.innovation_line_code", normalize(query.innovationLineCode()));

        return where.append(System.lineSeparator()).toString();
    }

    private static void appendTextFilter(StringBuilder where, MapSqlParameterSource params, String name, String column, String value) {
        if (value != null) {
            where.append(" AND ").append(column).append(" = :").append(name);
            params.addValue(name, value);
        }
    }

    private static void appendUuidFilter(StringBuilder where, MapSqlParameterSource params, String name, String column, UUID value) {
        if (value != null) {
            where.append(" AND ").append(column).append(" = :").append(name);
            params.addValue(name, value);
        }
    }

    private static ProjectApplicationSummaryResult toSummary(ResultSet rs) throws SQLException {
        return new ProjectApplicationSummaryResult(
                rs.getObject("id", UUID.class),
                rs.getString("title"),
                rs.getString("origin_type"),
                rs.getString("status"),
                rs.getString("event_name"),
                rs.getString("edition_name"),
                rs.getString("call_title"),
                rs.getString("challenge_title"),
                rs.getString("applicant_name"),
                rs.getObject("event_edition_id", UUID.class),
                rs.getObject("call_id", UUID.class),
                rs.getObject("challenge_id", UUID.class),
                rs.getString("innovation_line_code"),
                rs.getString("campus_code"),
                rs.getString("career_code"),
                rs.getObject("applicant_user_id", UUID.class),
                rs.getObject("team_id", UUID.class),
                rs.getObject("teacher_referrer_user_id", UUID.class),
                rs.getInt("member_count"),
                rs.getInt("document_count"),
                instant(rs, "created_at"),
                instant(rs, "updated_at"),
                instant(rs, "submitted_at")
        );
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase();
    }
}
