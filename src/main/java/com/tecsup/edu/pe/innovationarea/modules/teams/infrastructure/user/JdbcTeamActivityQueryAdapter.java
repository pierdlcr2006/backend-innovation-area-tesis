package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityActorResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActivityQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcTeamActivityQueryAdapter implements TeamActivityQueryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcTeamActivityQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TeamActivityResult> listByTeamId(UUID teamId) {
        var params = new MapSqlParameterSource("teamId", teamId);
        return jdbcTemplate.query("""
                        SELECT tp.id,
                               tp.type,
                               tp.description,
                               tp.occurred_at,
                               actor.id AS actor_id,
                               actor.full_name AS actor_full_name,
                               actor.email AS actor_email,
                               actor.user_type AS actor_user_type,
                               actor.campus_code AS actor_campus_code,
                               actor.photo_url AS actor_photo_url
                          FROM teams.team_participations tp
                          JOIN auth.users actor ON actor.id = tp.actor_id
                         WHERE tp.team_id = :teamId
                         ORDER BY tp.occurred_at DESC, tp.id DESC
                        """,
                params,
                (rs, rowNum) -> mapActivity(rs)
        );
    }

    private TeamActivityResult mapActivity(ResultSet rs) throws SQLException {
        return new TeamActivityResult(
                rs.getObject("id", UUID.class),
                actor(rs),
                rs.getString("type"),
                rs.getString("description"),
                instant(rs, "occurred_at")
        );
    }

    private TeamActivityActorResult actor(ResultSet rs) throws SQLException {
        return new TeamActivityActorResult(
                rs.getObject("actor_id", UUID.class),
                rs.getString("actor_full_name"),
                rs.getString("actor_email"),
                rs.getString("actor_user_type"),
                rs.getString("actor_campus_code"),
                rs.getString("actor_photo_url")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
