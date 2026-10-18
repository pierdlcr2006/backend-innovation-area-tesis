package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.application;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLinkPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import jakarta.persistence.EntityManager;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcTeamApplicationAdapter implements TeamApplicationLookupPort, TeamApplicationLinkPort {

    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    public JdbcTeamApplicationAdapter(JdbcTemplate jdbcTemplate, EntityManager entityManager) {
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<ApplicationSnapshot> findByIdForUpdate(UUID applicationId) {
        var rows = jdbcTemplate.query("""
                SELECT id, title, status, campus_code, applicant_user_id
                  FROM applications.project_applications
                 WHERE id = ?
                   FOR UPDATE
                """, (rs, rowNum) -> new ApplicationSnapshot(
                rs.getObject("id", UUID.class), rs.getString("title"), rs.getString("status"),
                rs.getString("campus_code"), rs.getObject("applicant_user_id", UUID.class), List.of()), applicationId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        List<UUID> members = jdbcTemplate.query("""
                SELECT user_id FROM applications.application_members
                 WHERE application_id = ? ORDER BY created_at, id
                """, (rs, rowNum) -> rs.getObject("user_id", UUID.class), applicationId);
        var row = rows.getFirst();
        return Optional.of(new ApplicationSnapshot(row.id(), row.title(), row.status(), row.campusCode(),
                row.applicantUserId(), members));
    }

    @Override
    public Optional<UUID> findTeamId(UUID applicationId) {
        return jdbcTemplate.query("""
                SELECT team_id FROM teams.application_teams WHERE application_id = ?
                """, (rs, rowNum) -> rs.getObject("team_id", UUID.class), applicationId).stream().findFirst();
    }

    @Override
    public void link(UUID applicationId, UUID teamId, Instant now) {
        entityManager.flush();
        jdbcTemplate.update("""
                INSERT INTO teams.application_teams (application_id, team_id, created_at)
                VALUES (?, ?, ?)
                """, applicationId, teamId, java.sql.Timestamp.from(now));
    }
}
