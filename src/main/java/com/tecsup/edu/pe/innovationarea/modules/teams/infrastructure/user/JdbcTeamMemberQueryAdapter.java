package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberUserResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamMemberQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcTeamMemberQueryAdapter implements TeamMemberQueryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcTeamMemberQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TeamMemberDetailsResult> listByTeamId(UUID teamId) {
        var params = new MapSqlParameterSource("teamId", teamId);
        return jdbcTemplate.query("""
                        SELECT tm.id,
                               tm.user_id,
                               tm.role,
                               tm.active,
                               tm.joined_at,
                               tm.removed_at,
                               u.id AS user_id_ref,
                               u.full_name AS user_full_name,
                               u.email AS user_email,
                               u.user_type AS user_user_type,
                               u.campus_code AS user_campus_code,
                               u.photo_url AS user_photo_url
                          FROM teams.team_members tm
                          JOIN auth.users u ON u.id = tm.user_id
                         WHERE tm.team_id = :teamId
                         ORDER BY tm.active DESC, tm.joined_at ASC, tm.id ASC
                        """,
                params,
                (rs, rowNum) -> mapMember(rs)
        );
    }

    private TeamMemberDetailsResult mapMember(ResultSet rs) throws SQLException {
        return new TeamMemberDetailsResult(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                user(rs),
                rs.getString("role"),
                rs.getBoolean("active"),
                instant(rs, "joined_at"),
                instant(rs, "removed_at")
        );
    }

    private TeamMemberUserResult user(ResultSet rs) throws SQLException {
        return new TeamMemberUserResult(
                rs.getObject("user_id_ref", UUID.class),
                rs.getString("user_full_name"),
                rs.getString("user_email"),
                rs.getString("user_user_type"),
                rs.getString("user_campus_code"),
                rs.getString("user_photo_url")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
