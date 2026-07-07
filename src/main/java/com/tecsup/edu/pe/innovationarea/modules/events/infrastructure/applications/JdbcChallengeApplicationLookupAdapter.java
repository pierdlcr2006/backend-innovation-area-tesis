package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.applications;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeApplicationLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcChallengeApplicationLookupAdapter implements ChallengeApplicationLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcChallengeApplicationLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsApplicationsByChallengeId(UUID challengeId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM applications.project_applications
                     WHERE challenge_id = ?
                )
                """, Boolean.class, challengeId);
        return Boolean.TRUE.equals(exists);
    }
}
