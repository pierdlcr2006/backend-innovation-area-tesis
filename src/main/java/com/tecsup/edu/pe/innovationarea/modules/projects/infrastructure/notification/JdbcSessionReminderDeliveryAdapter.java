package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.SessionReminderDeliveryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Component
public class JdbcSessionReminderDeliveryAdapter implements SessionReminderDeliveryPort {
    private final JdbcTemplate jdbc;
    private final NotificationUseCase notifications;

    public JdbcSessionReminderDeliveryAdapter(JdbcTemplate jdbc, NotificationUseCase notifications) {
        this.jdbc = jdbc;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public void sendOnce(UUID recipientId, SessionReminderCandidate session) {
        String body = "Recuerda la sesión de asesoría del proyecto '" + session.projectName()
                + "' programada para " + session.startsAt() + " (UTC).";
        String key = recipientId + ":" + session.sessionId() + ":" + session.startsAt();
        jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))", rs -> {
            rs.next();
            return true;
        }, key);
        Integer sent = jdbc.queryForObject("""
                SELECT COUNT(*) FROM notifications.user_notifications
                 WHERE user_id = ? AND event_type = 'SESSION_REMINDER'
                   AND reference_type = 'MENTOR_SESSION' AND reference_id = ? AND body LIKE ?
                """, Integer.class, recipientId, session.sessionId(), "%" + session.startsAt() + "%");
        if (sent != null && sent > 0) {
            return;
        }
        notifications.create(recipientId, NotificationEventType.SESSION_REMINDER,
                "Recordatorio de asesoría", body, "MENTOR_SESSION", session.sessionId());
    }
}
