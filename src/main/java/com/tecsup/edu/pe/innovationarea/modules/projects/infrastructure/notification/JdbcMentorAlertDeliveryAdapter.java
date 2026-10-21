package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAlertDeliveryPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Component
public class JdbcMentorAlertDeliveryAdapter implements MentorAlertDeliveryPort {
    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private final JdbcTemplate jdbc;
    private final NotificationUseCase notifications;

    public JdbcMentorAlertDeliveryAdapter(JdbcTemplate jdbc, NotificationUseCase notifications) {
        this.jdbc = jdbc;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public void sendOnce(UUID mentorId, MentorAlertResult alert, LocalDate date) {
        String key = mentorId + ":" + alert.projectId() + ":" + date;
        jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?, 0))", rs -> {
            rs.next();
            return true;
        }, key);
        var start = date.atStartOfDay(LIMA).toInstant();
        var end = date.plusDays(1).atStartOfDay(LIMA).toInstant();
        Integer alreadySent = jdbc.queryForObject("""
                SELECT COUNT(*) FROM notifications.user_notifications
                 WHERE user_id = ? AND event_type = 'PROJECT_DELAY_ALERT'
                   AND reference_type = 'PROJECT' AND reference_id = ?
                   AND created_at >= ? AND created_at < ?
                """, Integer.class, mentorId, alert.projectId(), Timestamp.from(start), Timestamp.from(end));
        if (alreadySent != null && alreadySent > 0) {
            return;
        }
        notifications.create(mentorId, NotificationEventType.PROJECT_DELAY_ALERT,
                "Alerta de seguimiento del proyecto", "El proyecto '" + alert.projectName()
                        + "' necesita atención. " + alert.message(), "PROJECT", alert.projectId());
    }
}
