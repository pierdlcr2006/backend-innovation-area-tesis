package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.audit;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActionAuditPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Component
public class JdbcTeamActionAuditAdapter implements TeamActionAuditPort {

    private final JdbcTemplate jdbc;

    public JdbcTeamActionAuditAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void record(UUID actorId, String method, String path, int responseStatus, long durationMs, Instant occurredAt) {
        jdbc.update("""
                INSERT INTO teams.team_action_audit
                    (id, actor_user_id, http_method, request_path, response_status, duration_ms, occurred_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), actorId, method, path, responseStatus, durationMs, Timestamp.from(occurredAt));
    }
}
