package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.events;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;

@Component
public class JdbcApplicationEventLookupAdapter implements ApplicationEventLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcApplicationEventLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsEdition(UUID editionId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.event_editions
                     WHERE id = ?
                       AND status = 'OPEN'
                )
                """, Boolean.class, editionId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsOpenCall(UUID callId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.calls_for_applications
                     WHERE id = ?
                       AND status = 'OPEN'
                       AND ? BETWEEN start_date AND end_date
                )
                """, Boolean.class, callId, LocalDate.now());
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsOpenChallenge(UUID challengeId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM events.challenges
                     WHERE id = ?
                       AND status = 'OPEN'
                )
                """, Boolean.class, challengeId);
        return Boolean.TRUE.equals(exists);
    }
}
