package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.applications;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallApplicationLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcCallApplicationLookupAdapter implements CallApplicationLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCallApplicationLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsApplicationsByCallId(UUID callId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM applications.project_applications
                     WHERE call_id = ?
                )
                """, Boolean.class, callId);
        return Boolean.TRUE.equals(exists);
    }
}
