package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.RoleNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserRolePersistenceAdapter implements UserRoleRepositoryPort {

    private final JdbcTemplate jdbcTemplate;

    public UserRolePersistenceAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void assignRole(UUID userId, String roleCode) {
        UUID roleId = roleId(roleCode);
        jdbcTemplate.update("""
                INSERT INTO auth.user_roles (user_id, role_id)
                VALUES (?, ?)
                ON CONFLICT (user_id, role_id) DO NOTHING
                """, userId, roleId);
    }

    @Override
    public void removeRole(UUID userId, String roleCode) {
        UUID roleId = roleId(roleCode);
        jdbcTemplate.update("DELETE FROM auth.user_roles WHERE user_id = ? AND role_id = ?", userId, roleId);
    }

    private UUID roleId(String roleCode) {
        return jdbcTemplate.query(
                        "SELECT id FROM auth.roles WHERE code = ?",
                        (rs, rowNum) -> rs.getObject("id", UUID.class),
                        roleCode.trim().toUpperCase()
                )
                .stream()
                .findFirst()
                .orElseThrow(() -> new RoleNotFoundException(roleCode));
    }
}
