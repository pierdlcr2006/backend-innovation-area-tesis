package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcTeamUserLookupAdapter implements UserLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTeamUserLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsActiveById(UUID userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM auth.users WHERE id = ? AND status = 'ACTIVE'",
                Integer.class,
                userId
        );
        return count != null && count > 0;
    }
}
