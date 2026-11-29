package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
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
                WHERE u.id = ? AND u.status = 'ACTIVE' AND r.code = 'TEACHER' AND r.active
                """, Integer.class, userId);
        return count != null && count > 0;
    }

    @Override
    public List<MentorCandidate> searchActiveTeachers(String search) {
        return jdbcTemplate.query("""
                SELECT u.id, u.full_name, u.email FROM auth.users u
                WHERE u.status = 'ACTIVE'
                  AND (strpos(lower(u.full_name), lower(?)) > 0 OR strpos(lower(u.email), lower(?)) > 0 OR ? = '')
                  AND EXISTS (
                      SELECT 1 FROM auth.user_roles ur JOIN auth.roles r ON r.id = ur.role_id
                      WHERE ur.user_id = u.id AND r.code = 'TEACHER' AND r.active
                  )
                ORDER BY lower(u.full_name), u.id
                LIMIT 25
                """, (rs, row) -> new MentorCandidate(rs.getObject("id", UUID.class),
                        rs.getString("full_name"), rs.getString("email")), search, search, search);
    }

    @Override
    public Map<UUID, MemberProfile> findMemberProfiles(List<UUID> userIds) {
        if (userIds.isEmpty()) return Map.of();
        return jdbcTemplate.query("SELECT id, full_name, photo_url FROM auth.users WHERE id = ANY (?)", ps ->
                ps.setArray(1, ps.getConnection().createArrayOf("uuid", userIds.toArray())), rs -> {
            Map<UUID, MemberProfile> profiles = new HashMap<>();
            while (rs.next()) {
                profiles.put(rs.getObject("id", UUID.class), new MemberProfile(rs.getString("full_name"), rs.getString("photo_url")));
            }
            return profiles;
        });
    }
}
