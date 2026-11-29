package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationProjectConversionPort;
import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JdbcApplicationProjectConversionAdapter implements ApplicationProjectConversionPort {
    private final JdbcTemplate jdbc;
    private final EntityManager entityManager;

    public JdbcApplicationProjectConversionAdapter(JdbcTemplate jdbc, EntityManager entityManager) {
        this.jdbc = jdbc;
        this.entityManager = entityManager;
    }

    @Override
    public boolean lockApplication(UUID applicationId) {
        return !jdbc.queryForList(
                "SELECT id FROM applications.project_applications WHERE id = ? FOR UPDATE",
                UUID.class, applicationId).isEmpty();
    }

    @Override
    public Optional<UUID> findProjectId(UUID applicationId) {
        return jdbc.queryForList(
                "SELECT project_id FROM applications.project_conversions WHERE application_id = ?",
                UUID.class, applicationId).stream().findFirst();
    }

    @Override
    public void link(UUID applicationId, UUID projectId, UUID actorId, Instant convertedAt) {
        // The JDBC link references the project inserted by JPA in this transaction.
        entityManager.flush();
        jdbc.update("""
                INSERT INTO applications.project_conversions (application_id, project_id, converted_by, converted_at)
                VALUES (?, ?, ?, ?)
                """, applicationId, projectId, actorId, OffsetDateTime.ofInstant(convertedAt, ZoneOffset.UTC));
    }
}
