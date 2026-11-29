package com.tecsup.edu.pe.innovationarea.modules.teams.infrastructure.user;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationUserResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcTeamInvitationQueryAdapter implements TeamInvitationQueryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcTeamInvitationQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TeamInvitationDetailsResult> listByTeamId(UUID teamId) {
        var params = new MapSqlParameterSource("teamId", teamId);
        return jdbcTemplate.query("""
                        SELECT ti.id,
                               ti.invited_user_id,
                               ti.invited_by,
                               ti.role,
                               ti.status,
                               ti.message,
                               ti.expires_at,
                               ti.responded_at,
                               ti.created_at,
                               invited.id AS invited_id,
                               invited.full_name AS invited_full_name,
                               invited.email AS invited_email,
                               invited.user_type AS invited_user_type,
                               invited.campus_code AS invited_campus_code,
                               invited.photo_url AS invited_photo_url,
                               inviter.id AS inviter_id,
                               inviter.full_name AS inviter_full_name,
                               inviter.email AS inviter_email,
                               inviter.user_type AS inviter_user_type,
                               inviter.campus_code AS inviter_campus_code,
                               inviter.photo_url AS inviter_photo_url
                          FROM teams.team_invitations ti
                          JOIN auth.users invited ON invited.id = ti.invited_user_id
                          JOIN auth.users inviter ON inviter.id = ti.invited_by
                         WHERE ti.team_id = :teamId
                         ORDER BY ti.created_at DESC, ti.id DESC
                        """,
                params,
                (rs, rowNum) -> mapInvitation(rs)
        );
    }

    private TeamInvitationDetailsResult mapInvitation(ResultSet rs) throws SQLException {
        return new TeamInvitationDetailsResult(
                rs.getObject("id", UUID.class),
                rs.getObject("invited_user_id", UUID.class),
                rs.getObject("invited_by", UUID.class),
                user(rs, "invited"),
                user(rs, "inviter"),
                rs.getString("role"),
                rs.getString("status"),
                rs.getString("message"),
                instant(rs, "expires_at"),
                instant(rs, "responded_at"),
                instant(rs, "created_at")
        );
    }

    private TeamInvitationUserResult user(ResultSet rs, String prefix) throws SQLException {
        return new TeamInvitationUserResult(
                rs.getObject(prefix + "_id", UUID.class),
                rs.getString(prefix + "_full_name"),
                rs.getString(prefix + "_email"),
                rs.getString(prefix + "_user_type"),
                rs.getString(prefix + "_campus_code"),
                rs.getString(prefix + "_photo_url")
        );
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getTimestamp(column);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
