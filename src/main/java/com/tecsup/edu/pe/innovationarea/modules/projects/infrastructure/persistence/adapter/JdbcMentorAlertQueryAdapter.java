package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertQueryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JdbcMentorAlertQueryAdapter implements MentorAlertQueryPort {
    private final JdbcTemplate jdbc;

    public JdbcMentorAlertQueryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<MentorAlertCandidate> findByMentor(UUID mentorId) {
        return jdbc.query("""
                SELECT p.id, p.name, m.joined_at,
                       COALESCE((SELECT MAX(e.occurred_at) FROM projects.project_timeline_events e
                                 WHERE e.project_id = p.id AND e.type IN
                                   ('PROJECT_CREATED', 'PROJECT_UPDATED', 'STAGE_ADDED', 'STAGE_COMPLETED',
                                    'DOCUMENT_UPLOADED', 'DELIVERABLE_SUBMITTED', 'KPI_RECORDED')), p.created_at) AS last_progress_at,
                       (SELECT MIN(s.end_date) FROM projects.project_stages s
                         WHERE s.project_id = p.id AND s.completed = FALSE
                           AND s.end_date < (CURRENT_TIMESTAMP AT TIME ZONE 'America/Lima')::date) AS oldest_overdue,
                       (SELECT MAX(COALESCE(c.edited_at, c.created_at)) FROM projects.project_comments c
                         WHERE c.project_id = p.id AND c.author_id = m.user_id
                           AND c.comment_kind = 'MENTOR_FEEDBACK' AND c.deleted_at IS NULL
                           AND c.created_at >= m.joined_at) AS last_feedback_at
                  FROM projects.projects p
                  JOIN projects.project_members m ON m.project_id = p.id
                 WHERE m.user_id = ? AND m.role = 'MENTOR' AND m.active = TRUE
                   AND p.deleted = FALSE
                   AND p.status IN ('DRAFT', 'SUBMITTED', 'IN_REVIEW', 'APPROVED', 'INCUBATION')
                """, (rs, row) -> new MentorAlertCandidate(mentorId, rs.getObject("id", UUID.class),
                rs.getString("name"), rs.getObject("oldest_overdue", java.time.LocalDate.class),
                rs.getTimestamp("last_progress_at").toInstant(),
                rs.getTimestamp("last_feedback_at") == null ? null : rs.getTimestamp("last_feedback_at").toInstant(),
                rs.getTimestamp("joined_at").toInstant()), mentorId);
    }

    @Override
    public List<UUID> findActiveMentorIds() {
        return jdbc.queryForList("""
                SELECT DISTINCT m.user_id FROM projects.project_members m
                JOIN projects.projects p ON p.id = m.project_id
                WHERE m.role = 'MENTOR' AND m.active = TRUE AND p.deleted = FALSE
                  AND p.status IN ('DRAFT', 'SUBMITTED', 'IN_REVIEW', 'APPROVED', 'INCUBATION')
                """, UUID.class);
    }
}
