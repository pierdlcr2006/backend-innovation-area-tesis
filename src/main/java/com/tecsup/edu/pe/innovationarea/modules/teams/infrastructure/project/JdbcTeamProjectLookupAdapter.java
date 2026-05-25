package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.ProjectLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcTeamProjectLookupAdapter implements ProjectLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcTeamProjectLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsActiveById(UUID projectId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM projects.projects WHERE id = ? AND deleted = FALSE",
                Integer.class,
                projectId
        );
        return count != null && count > 0;
    }
}
