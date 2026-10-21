package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcProjectUserLookupAdapter implements UserLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcProjectUserLookupAdapter(JdbcTemplate jdbcTemplate) {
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

    @Override
    public boolean isActiveTeacher(UUID userId) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(1) FROM auth.users u
                JOIN auth.user_roles ur ON ur.user_id = u.id
                JOIN auth.roles r ON r.id = ur.role_id
                WHERE u.id = ? AND u.status = 'ACTIVE' AND r.code = 'TEACHER'
                """, Integer.class, userId);
        return count != null && count > 0;
    }
}
