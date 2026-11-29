package com.tecsup.edu.pe.innovationarea.modules.reports.infrastructure.query;

import com.tecsup.edu.pe.innovationarea.modules.reports.application.port.out.MentorLoadReportQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorLoadReport;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.MentorReportCharts;
import com.tecsup.edu.pe.innovationarea.modules.reports.domain.model.ReportFilter;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;
import java.util.UUID;

@Repository
public class JdbcMentorLoadReportQueryAdapter implements MentorLoadReportQueryPort {
    private static final String SESSION_SCOPE = """
            FROM projects.mentor_sessions s JOIN projects.projects p ON p.id = s.project_id
            WHERE s.mentor_id = :mentor AND p.deleted = FALSE
            """;
    private static final String ACTIVE_PROJECT = """
            p.deleted = FALSE AND EXISTS (
                SELECT 1 FROM projects.project_members m WHERE m.project_id = p.id
                  AND m.user_id = :mentor AND m.role = 'MENTOR' AND m.active = TRUE)
            """;

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcMentorLoadReportQueryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public MentorLoadReport query(UUID mentorId, ReportFilter filter) {
        var parameters = parameters(mentorId, filter);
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

    @Override
    public MentorReportCharts charts(UUID mentorId, ReportFilter filter) {
        var params = parameters(mentorId, filter);
        String sessionRange = bounds("s.starts_at", filter);
        var weeks = jdbc.query("""
                SELECT date_trunc('week', s.starts_at AT TIME ZONE 'UTC')::date AS monday,
                       COUNT(*) FILTER (WHERE s.status = 'DONE') AS done,
                       COUNT(*) FILTER (WHERE s.status = 'SCHEDULED') AS scheduled
                """ + SESSION_SCOPE + " AND s.status IN ('DONE', 'SCHEDULED')" + sessionRange
                + " GROUP BY monday ORDER BY monday", params,
                (rs, row) -> new MentorReportCharts.Week(rs.getObject("monday", LocalDate.class),
                        rs.getLong("done"), rs.getLong("scheduled")));
        var hours = jdbc.query("""
                SELECT p.name, SUM(s.duration_minutes) AS minutes
                """ + SESSION_SCOPE + " AND s.status = 'DONE'" + sessionRange
                + " GROUP BY p.id, p.name ORDER BY minutes DESC, p.name, p.id", params,
                (rs, row) -> new MentorReportCharts.Hours(rs.getString("name"), rs.getLong("minutes")));
        var progress = jdbc.query("""
                SELECT p.name,
                       COUNT(s.id) FILTER (WHERE s.completed) AS done,
                       COUNT(s.id) FILTER (WHERE NOT s.completed AND (s.end_date IS NULL OR s.end_date >= CURRENT_DATE)) AS pending,
                       COUNT(s.id) FILTER (WHERE NOT s.completed AND s.end_date < CURRENT_DATE) AS overdue
                FROM projects.projects p LEFT JOIN projects.project_stages s ON s.project_id = p.id
                WHERE
                """ + ACTIVE_PROJECT + " GROUP BY p.id, p.name, p.updated_at ORDER BY p.updated_at DESC, p.id DESC", params,
                (rs, row) -> new MentorReportCharts.Progress(rs.getString("name"), rs.getLong("done"),
                        rs.getLong("pending"), rs.getLong("overdue")));
        var deliveries = jdbc.query("""
                SELECT s.end_date, p.name AS project, s.name AS milestone
                FROM projects.project_stages s JOIN projects.projects p ON p.id = s.project_id
                WHERE NOT s.completed AND s.end_date >= CURRENT_DATE
                  AND p.status IN ('DRAFT', 'SUBMITTED', 'IN_REVIEW', 'APPROVED', 'INCUBATION')
                  AND
                """ + ACTIVE_PROJECT + " ORDER BY s.end_date, s.id LIMIT 5", params,
                (rs, row) -> new MentorReportCharts.Delivery(rs.getObject("end_date", LocalDate.class),
                        rs.getString("project"), rs.getString("milestone")));
        return new MentorReportCharts(fillWeeks(weeks, filter), hours, progress, deliveries);
    }

    private List<MentorReportCharts.Week> fillWeeks(List<MentorReportCharts.Week> weeks, ReportFilter filter) {
        if (weeks.isEmpty()) return weeks;
        var monday = TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY);
        LocalDate first = filter.from() == null ? weeks.getFirst().monday() : filter.from().with(monday);
        LocalDate last = filter.to() == null ? weeks.getLast().monday() : filter.to().with(monday);
        long intervals = java.time.temporal.ChronoUnit.WEEKS.between(first, last);
        if (intervals > 104) return weeks;
        var byDate = weeks.stream().collect(Collectors.toMap(MentorReportCharts.Week::monday, Function.identity()));
        return LongStream.rangeClosed(0, intervals).mapToObj(first::plusWeeks)
                .map(date -> byDate.getOrDefault(date, new MentorReportCharts.Week(date, 0, 0))).toList();
    }

    private MapSqlParameterSource parameters(UUID mentorId, ReportFilter filter) {
        var parameters = new MapSqlParameterSource().addValue("mentor", mentorId);
        if (filter.from() != null) {
            parameters.addValue("from", Timestamp.from(filter.from().atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        if (filter.to() != null) {
            parameters.addValue("toExclusive", Timestamp.from(filter.to().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)));
        }
        return parameters;
    }

    private String bounds(String dateColumn, ReportFilter filter) {
        String from = filter.from() == null ? "" : " AND " + dateColumn + " >= :from";
        String to = filter.to() == null ? "" : " AND " + dateColumn + " < :toExclusive";
        return from + to;
    }

    private long count(String base, String dateColumn, ReportFilter filter, MapSqlParameterSource parameters) {
        return jdbc.queryForObject(base + bounds(dateColumn, filter), parameters, Long.class);
    }
}
