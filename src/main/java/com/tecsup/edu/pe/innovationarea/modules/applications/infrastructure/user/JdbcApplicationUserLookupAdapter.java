package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class JdbcApplicationUserLookupAdapter implements ApplicationUserLookupPort {

    private final JdbcTemplate jdbcTemplate;

    public JdbcApplicationUserLookupAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsActiveById(UUID userId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM auth.users
                     WHERE id = ?
                       AND status = 'ACTIVE'
                )
                """, Boolean.class, userId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean existsActiveTeacherById(UUID userId) {
        Boolean exists = jdbcTemplate.queryForObject("""
                SELECT EXISTS(
                    SELECT 1
                      FROM auth.users u
                 LEFT JOIN auth.user_roles ur ON ur.user_id = u.id
                 LEFT JOIN auth.roles r ON r.id = ur.role_id
                     WHERE u.id = ?
                       AND u.status = 'ACTIVE'
                       AND (u.user_type = 'TEACHER' OR r.code = 'TEACHER')
                )
                """, Boolean.class, userId);
        return Boolean.TRUE.equals(exists);
    }
}
