package com.tecsup.edu.pe.innovationarea.modules.intelligence.infrastructure.project;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectChatScopePort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcProjectChatScopeAdapter implements ProjectChatScopePort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectChatScopeAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsActiveProject(UUID projectId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                        SELECT EXISTS (
                            SELECT 1
                              FROM projects.projects
                             WHERE id = :projectId
                               AND deleted = FALSE
                        )
                        """,
                new MapSqlParameterSource("projectId", projectId),
                Boolean.class
        );
        return Boolean.TRUE.equals(exists);
    }
}
