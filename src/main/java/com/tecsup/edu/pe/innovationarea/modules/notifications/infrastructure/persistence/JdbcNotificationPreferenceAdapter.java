package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.persistence;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPreferencePort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class JdbcNotificationPreferenceAdapter implements NotificationPreferencePort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcNotificationPreferenceAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean enabled(UUID userId, NotificationEventType eventType) {
        var values = jdbc.query("""
                SELECT enabled FROM notifications.notification_preferences
                WHERE user_id = :userId AND event_type = :eventType
                """, Map.of("userId", userId, "eventType", eventType.name()),
                (row, index) -> row.getBoolean("enabled"));
        return values.isEmpty() || values.getFirst();
    }

    @Override
    public List<NotificationPreference> list(UUID userId) {
        return jdbc.query("""
                SELECT event_type, enabled FROM notifications.notification_preferences WHERE user_id = :userId
                """, Map.of("userId", userId), (row, index) -> new NotificationPreference(
                NotificationEventType.valueOf(row.getString("event_type")), row.getBoolean("enabled")));
    }

    @Override
    public void set(UUID userId, NotificationEventType eventType, boolean enabled, Instant now) {
        var params = new MapSqlParameterSource().addValue("userId", userId)
                .addValue("eventType", eventType.name()).addValue("enabled", enabled)
                .addValue("updatedAt", Timestamp.from(now));
        if (update(params) == 0) {
            try {
                jdbc.update("""
                        INSERT INTO notifications.notification_preferences (user_id, event_type, enabled, updated_at)
                        VALUES (:userId, :eventType, :enabled, :updatedAt)
                        """, params);
            } catch (DuplicateKeyException race) {
                update(params);
            }
        }
    }

    private int update(MapSqlParameterSource params) {
        return jdbc.update("""
                UPDATE notifications.notification_preferences SET enabled = :enabled, updated_at = :updatedAt
                WHERE user_id = :userId AND event_type = :eventType
                """, params);
    }
}
