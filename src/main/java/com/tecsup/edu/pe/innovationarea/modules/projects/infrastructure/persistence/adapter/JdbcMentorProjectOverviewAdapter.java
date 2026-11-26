package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorProjectOverviewResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult.Milestone;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorProjectOverviewQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcMentorProjectOverviewAdapter implements MentorProjectOverviewQueryPort {
    private static final String ACTIVE_MENTORSHIP = """
                p.deleted = FALSE
                AND EXISTS (SELECT 1 FROM projects.project_members m
                             WHERE m.project_id = p.id AND m.user_id = :mentorUserId
                               AND m.role = 'MENTOR' AND m.active = TRUE)
            """;
    private static final String PENDING_MILESTONES = """
                SELECT s.id, s.name AS stage_name, s.end_date, p.id AS project_id, p.name AS project_name
                  FROM projects.project_stages s
                  JOIN projects.projects p ON p.id = s.project_id
                 WHERE s.completed = FALSE
                   AND p.status IN ('DRAFT', 'SUBMITTED', 'IN_REVIEW', 'APPROVED', 'INCUBATION')
                   AND
            """ + ACTIVE_MENTORSHIP;
    private final NamedParameterJdbcTemplate jdbc;

    public JdbcMentorProjectOverviewAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MentorProjectOverviewResult> findActiveMentorships(UUID mentorUserId) {
        var params = new MapSqlParameterSource().addValue("mentorUserId", mentorUserId);
        return jdbc.query("""
                SELECT p.id, p.name, p.status, p.updated_at,
                       (SELECT COUNT(*) FROM projects.project_stages s WHERE s.project_id = p.id) AS total_stages,
                       (SELECT COUNT(*) FROM projects.project_stages s WHERE s.project_id = p.id AND s.completed = TRUE) AS completed_stages,
                       (SELECT COUNT(*) FROM projects.project_stages s WHERE s.project_id = p.id AND s.completed = FALSE AND s.end_date < CURRENT_DATE) AS overdue_stages,
                       (SELECT COUNT(*) FROM projects.project_stages s WHERE s.project_id = p.id AND s.completed = FALSE AND s.end_date BETWEEN CURRENT_DATE AND CURRENT_DATE + 7) AS upcoming_stages,
                       (SELECT MIN(s.end_date) FROM projects.project_stages s WHERE s.project_id = p.id AND s.completed = FALSE AND s.end_date >= CURRENT_DATE) AS next_due_date,
                       (SELECT c.comment_text FROM projects.project_comments c WHERE c.project_id = p.id AND c.comment_kind = 'MENTOR_FEEDBACK' AND c.deleted_at IS NULL ORDER BY COALESCE(c.edited_at, c.created_at) DESC, c.id DESC LIMIT 1) AS last_feedback,
                       (SELECT COALESCE(c.edited_at, c.created_at) FROM projects.project_comments c WHERE c.project_id = p.id AND c.comment_kind = 'MENTOR_FEEDBACK' AND c.deleted_at IS NULL ORDER BY COALESCE(c.edited_at, c.created_at) DESC, c.id DESC LIMIT 1) AS last_feedback_at,
                       (SELECT t.id FROM teams.team_projects tp JOIN teams.teams t ON t.id = tp.team_id WHERE tp.project_id = p.id AND tp.active = TRUE AND t.deleted = FALSE ORDER BY tp.linked_at DESC, tp.id DESC LIMIT 1) AS team_id,
                       (SELECT t.name FROM teams.team_projects tp JOIN teams.teams t ON t.id = tp.team_id WHERE tp.project_id = p.id AND tp.active = TRUE AND t.deleted = FALSE ORDER BY tp.linked_at DESC, tp.id DESC LIMIT 1) AS team_name
                  FROM projects.projects p
                 WHERE
                """ + ACTIVE_MENTORSHIP + "ORDER BY p.updated_at DESC, p.id DESC", params, (rs, row) -> {
            int total = rs.getInt("total_stages");
            int completed = rs.getInt("completed_stages");
            return new MentorProjectOverviewResult(
                    rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("status"),
                    total == 0 ? 0 : (int) Math.round(completed * 100.0 / total),
                    total, completed, rs.getInt("overdue_stages"), rs.getInt("upcoming_stages"),
                    rs.getObject("next_due_date", java.time.LocalDate.class), rs.getString("last_feedback"),
                    rs.getTimestamp("last_feedback_at") == null ? null : rs.getTimestamp("last_feedback_at").toInstant(),
                    rs.getObject("team_id", UUID.class), rs.getString("team_name"),
                    rs.getTimestamp("updated_at").toInstant());
        });
    }

    @Override
    public Optional<Milestone> findOldestOverdueMilestone(UUID mentorUserId, LocalDate today) {
        return findMilestones(mentorUserId, today, 1, "AND s.end_date < :today").stream().findFirst();
    }

    @Override
    public List<Milestone> findUpcomingMilestones(UUID mentorUserId, LocalDate today, int limit) {
        return findMilestones(mentorUserId, today, limit, "AND s.end_date >= :today");
    }

    private List<Milestone> findMilestones(UUID mentorUserId, LocalDate today, int limit, String dueDateClause) {
        return jdbc.query(PENDING_MILESTONES + dueDateClause + " ORDER BY s.end_date, s.id LIMIT :limit",
                new MapSqlParameterSource().addValue("mentorUserId", mentorUserId)
                        .addValue("today", today).addValue("limit", limit),
                (rs, row) -> new Milestone(rs.getObject("id", UUID.class), rs.getObject("project_id", UUID.class),
                        rs.getString("project_name"), rs.getString("stage_name"), rs.getObject("end_date", LocalDate.class)));
    }
}
