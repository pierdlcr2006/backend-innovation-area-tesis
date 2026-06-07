package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
public class JdbcApplicationEventLookupAdapter implements ApplicationEventLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcApplicationEventLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<String> findOpenEditionEventType(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT event.event_type
                  FROM events.event_editions edition
                  JOIN events.innovation_events event ON event.id = edition.event_id
                 WHERE edition.id = ?
                   AND edition.status = 'OPEN'
                   AND event.active = TRUE
                """, rs -> rs.next() ? Optional.of(rs.getString("event_type")) : Optional.empty(), editionId);
    }

    @Override
    public Optional<UUID> findActiveOpenCallIdForEdition(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT id
                  FROM events.calls_for_applications
                 WHERE edition_id = ?
                   AND status = 'OPEN'
                   AND ? BETWEEN start_date AND end_date
                 ORDER BY created_at DESC
                 LIMIT 1
                """, rs -> rs.next() ? Optional.of(rs.getObject("id", UUID.class)) : Optional.empty(),
                editionId, LocalDate.now());
    }

    @Override
    public Optional<UUID> findOpenChallengeIdForEdition(UUID editionId) {
        return jdbcTemplate.query("""
                SELECT id
                  FROM events.challenges
                 WHERE edition_id = ?
                   AND status = 'OPEN'
                 ORDER BY created_at DESC
                 LIMIT 1
                """, rs -> rs.next() ? Optional.of(rs.getObject("id", UUID.class)) : Optional.empty(), editionId);
    }

    @Override
    public boolean existsOpenCallForEdition(UUID callId, UUID editionId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.calls_for_applications
                     WHERE id = ?
                       AND edition_id = ?
                       AND status = 'OPEN'
                       AND ? BETWEEN start_date AND end_date
                )
                """, Boolean.class, callId, editionId, LocalDate.now());
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsOpenChallengeForEdition(UUID challengeId, UUID editionId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.challenges
                     WHERE id = ?
                       AND edition_id = ?
                       AND status = 'OPEN'
                )
                """, Boolean.class, challengeId, editionId);
        return Boolean.TRUE.equals(exists);
    }
}
