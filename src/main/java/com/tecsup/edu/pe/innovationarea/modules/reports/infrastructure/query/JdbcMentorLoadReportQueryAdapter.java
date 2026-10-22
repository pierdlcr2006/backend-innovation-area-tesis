package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.query;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.MentorLoadReportQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.util.UUID;

@Repository
public class JdbcMentorLoadReportQueryAdapter implements MentorLoadReportQueryPort {
    private final NamedParameterJdbcTemplate jdbc;

    public JdbcMentorLoadReportQueryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public MentorLoadReport query(UUID mentorId, ReportFilter filter) {
        var parameters = new MapSqlParameterSource().addValue("mentor", mentorId);
        if (filter.from() != null) {
            parameters.addValue("from", Timestamp.from(filter.from().atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        if (filter.to() != null) {
            parameters.addValue("toExclusive", Timestamp.from(filter.to().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        long projects = count("""
                SELECT COUNT(DISTINCT m.project_id) FROM projects.project_members m
                JOIN projects.projects p ON p.id = m.project_id
                WHERE m.user_id = :mentor AND m.role = 'MENTOR' AND p.deleted = FALSE
                """, "m.joined_at", filter, parameters);
        long sessions = count("""
                SELECT COUNT(*) FROM projects.mentor_sessions s
                JOIN projects.projects p ON p.id = s.project_id
                WHERE s.mentor_id = :mentor AND s.status <> 'CANCELLED' AND p.deleted = FALSE
                """, "s.starts_at", filter, parameters);
        long feedback = count("""
                SELECT COUNT(*) FROM projects.project_comments c
                JOIN projects.projects p ON p.id = c.project_id
                WHERE c.author_id = :mentor AND c.comment_kind = 'MENTOR_FEEDBACK'
                  AND c.deleted_at IS NULL AND p.deleted = FALSE
                """, "c.created_at", filter, parameters);
        long evaluations = count("""
                SELECT COUNT(*) FROM (
                    SELECT e.created_at AS happened_at FROM projects.deliverable_evaluations e
                    JOIN projects.projects p ON p.id = e.project_id
                    WHERE e.mentor_id = :mentor AND p.deleted = FALSE
                    UNION ALL
                    SELECT e.evaluated_at AS happened_at FROM projects.project_evaluations e
                    JOIN projects.projects p ON p.id = e.project_id
                    WHERE e.reviewer_id = :mentor AND p.deleted = FALSE
                ) own_evaluations WHERE 1 = 1
                """, "own_evaluations.happened_at", filter, parameters);
        return new MentorLoadReport(mentorId, filter.from(), filter.to(), projects, sessions, feedback, evaluations);
    }

    private long count(String base, String dateColumn, ReportFilter filter, MapSqlParameterSource parameters) {
        var sql = new StringBuilder(base);
        if (filter.from() != null) {
            sql.append(" AND ").append(dateColumn).append(" >= :from");
        }
        if (filter.to() != null) {
            sql.append(" AND ").append(dateColumn).append(" < :toExclusive");
        }
        return jdbc.queryForObject(sql.toString(), parameters, Long.class);
    }
}
