package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityActorResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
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
                               tp.target_user_id,
                               tp.type,
                               tp.description,
                               target.full_name AS target_full_name,
                               tp.occurred_at,
                               actor.id AS actor_id,
                               actor.full_name AS actor_full_name,
                               actor.email AS actor_email,
                               actor.user_type AS actor_user_type,
                               actor.campus_code AS actor_campus_code,
                               actor.photo_url AS actor_photo_url
                          FROM teams.team_participations tp
                          JOIN auth.users actor ON actor.id = tp.actor_id
                          LEFT JOIN auth.users target ON target.id = tp.target_user_id
                         WHERE tp.team_id = :teamId
                         ORDER BY tp.occurred_at DESC, tp.id DESC
                        """,
                params,
                (rs, rowNum) -> mapActivity(rs)
        );
    }

    @Override
    public PagedResult<TeamActivityResult> search(UUID teamId, UUID memberId, String type, int page, int size) {
        var params = new MapSqlParameterSource("teamId", teamId)
                .addValue("memberId", memberId)
                .addValue("type", type)
                .addValue("limit", size)
                .addValue("offset", page * size);
        String where = " WHERE tp.team_id = :teamId"
                + (memberId == null ? "" : " AND (tp.target_user_id = :memberId OR tp.actor_id = :memberId)")
                + (type == null ? "" : " AND tp.type = :type");
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM teams.team_participations tp" + where,
                params, Long.class);
        var content = jdbcTemplate.query("""
                SELECT tp.id, tp.target_user_id, tp.type, tp.description, tp.occurred_at,
                       target.full_name AS target_full_name,
                       actor.id AS actor_id, actor.full_name AS actor_full_name,
                       actor.email AS actor_email, actor.user_type AS actor_user_type,
                       actor.campus_code AS actor_campus_code, actor.photo_url AS actor_photo_url
                  FROM teams.team_participations tp
                  JOIN auth.users actor ON actor.id = tp.actor_id
                  LEFT JOIN auth.users target ON target.id = tp.target_user_id
                """ + where + " ORDER BY tp.occurred_at DESC, tp.id DESC LIMIT :limit OFFSET :offset",
                params, (rs, rowNum) -> mapActivity(rs));
        long count = total == null ? 0 : total;
        int pages = count == 0 ? 0 : (int) Math.ceil((double) count / size);
        return new PagedResult<>(content, page, size, count, pages, page == 0, pages == 0 || page + 1 >= pages);
    }

    private TeamActivityResult mapActivity(ResultSet rs) throws SQLException {
        return new TeamActivityResult(
                rs.getObject("id", UUID.class),
                actor(rs),
                rs.getObject("target_user_id", UUID.class),
                rs.getString("type"),
                localizedDescription(rs.getString("type"), rs.getString("target_full_name")),
                instant(rs, "occurred_at")
        );
    }

    private String localizedDescription(String type, String targetName) {
        String person = targetName == null || targetName.isBlank() ? "un integrante" : targetName;
        return switch (type) {
            case "TEAM_CREATED" -> "Se creó el equipo";
            case "TEAM_UPDATED" -> "Se actualizaron los datos del equipo";
            case "MEMBER_INVITED" -> "Se invitó a " + person + " al equipo";
            case "INVITATION_ACCEPTED" -> person + " aceptó la invitación al equipo";
            case "INVITATION_REJECTED" -> person + " rechazó la invitación al equipo";
            case "INVITATION_CANCELLED" -> "Se canceló la invitación de " + person;
            case "MEMBER_REMOVED" -> "Se retiró a " + person + " del equipo";
            case "MEMBER_LEFT" -> person + " salió del equipo";
            case "ROLE_CHANGED" -> "Se cambió el rol de " + person;
            case "PROJECT_LINKED" -> "Se vinculó un proyecto al equipo";
            case "PROJECT_UNLINKED" -> "Se desvinculó un proyecto del equipo";
            case "TEAM_ARCHIVED" -> "Se archivó el equipo";
            default -> "Se registró una acción en el equipo";
        };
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
