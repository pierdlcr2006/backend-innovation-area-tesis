package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.SessionReminderQueryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcSessionReminderQueryAdapter implements SessionReminderQueryPort {
    private final JdbcTemplate jdbc;

    public JdbcSessionReminderQueryAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<SessionReminderCandidate> dueBetween(Instant now, Instant until) {
        return jdbc.query("""
                SELECT s.id, s.project_id, s.mentor_id, s.starts_at, p.name AS project_name
                  FROM projects.mentor_sessions s
                  JOIN projects.projects p ON p.id = s.project_id
                 WHERE s.status = 'SCHEDULED' AND s.starts_at > ? AND s.starts_at <= ?
                   AND p.deleted = FALSE
                   AND EXISTS (SELECT 1 FROM projects.project_members m
                                WHERE m.project_id = s.project_id AND m.user_id = s.mentor_id
                                  AND m.role = 'MENTOR' AND m.active = TRUE)
                 ORDER BY s.starts_at, s.id
                """, (rs, row) -> new SessionReminderCandidate(rs.getObject("id", UUID.class),
                rs.getObject("project_id", UUID.class), rs.getObject("mentor_id", UUID.class),
                rs.getString("project_name"), rs.getTimestamp("starts_at").toInstant()),
                Timestamp.from(now), Timestamp.from(until));
    }
}
