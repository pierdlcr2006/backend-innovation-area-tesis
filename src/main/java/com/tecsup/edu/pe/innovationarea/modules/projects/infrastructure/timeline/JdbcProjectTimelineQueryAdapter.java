package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.timeline;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineActorResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTimelineEventResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectTimelineQueryPort;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class JdbcProjectTimelineQueryAdapter implements ProjectTimelineQueryPort {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public JdbcProjectTimelineQueryAdapter(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ProjectTimelineEventResult> listByProjectId(UUID projectId) {
        var params = new MapSqlParameterSource("projectId", projectId);
        return jdbcTemplate.query("""
                        SELECT pte.id,
                               pte.type,
                               pte.description,
                               pte.actor_id,
                               pte.occurred_at,
                               actor.id AS actor_ref_id,
                               actor.full_name AS actor_full_name,
                               actor.email AS actor_email,
                               actor.user_type AS actor_user_type,
                               actor.campus_code AS actor_campus_code,
                               actor.photo_url AS actor_photo_url
                          FROM projects.project_timeline_events pte
                          JOIN auth.users actor ON actor.id = pte.actor_id
                         WHERE pte.project_id = :projectId
                         ORDER BY pte.occurred_at DESC, pte.id DESC
                        """,
                params,
                (rs, rowNum) -> mapTimelineEvent(rs)
        );
    }

    private ProjectTimelineEventResult mapTimelineEvent(ResultSet rs) throws SQLException {
        return new ProjectTimelineEventResult(
                rs.getObject("id", UUID.class),
                rs.getString("type"),
                rs.getString("description"),
                rs.getObject("actor_id", UUID.class),
                actor(rs),
                instant(rs, "occurred_at")
        );
    }

    private ProjectTimelineActorResult actor(ResultSet rs) throws SQLException {
        return new ProjectTimelineActorResult(
                rs.getObject("actor_ref_id", UUID.class),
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
