package com.tecsup.edu.pe.innovationarea.modules.notifications.infrastructure.persistence;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Repository
public class JdbcNotificationRepositoryAdapter implements NotificationRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcNotificationRepositoryAdapter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void create(Notification notification) {
        jdbc.update("""
                INSERT INTO notifications.user_notifications
                (id, user_id, event_type, title, body, reference_type, reference_id, created_at)
                VALUES (:id, :userId, :eventType, :title, :body, :referenceType, :referenceId, :createdAt)
                """, new MapSqlParameterSource()
                .addValue("id", notification.id()).addValue("userId", notification.userId())
                .addValue("eventType", notification.eventType().name()).addValue("title", notification.title())
                .addValue("body", notification.body()).addValue("referenceType", notification.referenceType())
                .addValue("referenceId", notification.referenceId())
                .addValue("createdAt", timestamp(notification.createdAt())));
    }

    @Override
    public NotificationPage page(UUID userId, boolean includeArchived, Boolean read, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE user_id = :userId");
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("userId", userId);
        if (!includeArchived) {
            where.append(" AND archived_at IS NULL");
        }
        if (read != null) {
            where.append(read ? " AND read_at IS NOT NULL" : " AND read_at IS NULL");
        }
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM notifications.user_notifications" + where,
                params, Long.class);
        Long unread = jdbc.queryForObject("""
                SELECT COUNT(*) FROM notifications.user_notifications
                WHERE user_id = :userId AND read_at IS NULL AND archived_at IS NULL
                """, params, Long.class);
        params.addValue("limit", size).addValue("offset", (long) page * size);
        var content = jdbc.query("SELECT * FROM notifications.user_notifications" + where
                        + " ORDER BY created_at DESC, id DESC LIMIT :limit OFFSET :offset", params, mapper());
        long count = total == null ? 0 : total;
        return new NotificationPage(content, page, size, count, unread == null ? 0 : unread,
                ((long) page + 1) * size < count);
    }

    @Override
    public boolean markRead(UUID id, UUID userId, Instant now) {
        return jdbc.update("""
                UPDATE notifications.user_notifications SET read_at = COALESCE(read_at, :now)
                WHERE id = :id AND user_id = :userId
                """, new MapSqlParameterSource().addValue("id", id).addValue("userId", userId)
                .addValue("now", timestamp(now))) == 1;
    }

    @Override
    public int markAllRead(UUID userId, Instant now) {
        return jdbc.update("""
                UPDATE notifications.user_notifications SET read_at = :now
                WHERE user_id = :userId AND read_at IS NULL AND archived_at IS NULL
                """, new MapSqlParameterSource().addValue("userId", userId).addValue("now", timestamp(now)));
    }

    @Override
    public boolean archive(UUID id, UUID userId, Instant now) {
        return jdbc.update("""
                UPDATE notifications.user_notifications SET archived_at = :now
                WHERE id = :id AND user_id = :userId AND archived_at IS NULL
                """, new MapSqlParameterSource().addValue("id", id).addValue("userId", userId)
                .addValue("now", timestamp(now))) == 1;
    }

    private RowMapper<Notification> mapper() {
        return (row, index) -> new Notification(row.getObject("id", UUID.class),
                row.getObject("user_id", UUID.class), NotificationEventType.valueOf(row.getString("event_type")),
                row.getString("title"), row.getString("body"), row.getString("reference_type"),
                row.getObject("reference_id", UUID.class), instant(row.getTimestamp("read_at")),
                instant(row.getTimestamp("archived_at")), row.getTimestamp("created_at").toInstant());
    }

    private static Timestamp timestamp(Instant value) {
        return Timestamp.from(value);
    }

    private static Instant instant(Timestamp value) {
        return value == null ? null : value.toInstant();
    }
}
