package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.Instant;
import java.util.UUID;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JdbcSessionReminderDeliveryAdapterTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final NotificationUseCase notifications = mock(NotificationUseCase.class);
    private final JdbcSessionReminderDeliveryAdapter adapter = new JdbcSessionReminderDeliveryAdapter(jdbc, notifications);
    private final UUID user = UUID.randomUUID();
    private final SessionReminderCandidate session = new SessionReminderCandidate(UUID.randomUUID(),
            UUID.randomUUID(), UUID.randomUUID(), "Proyecto", Instant.parse("2026-10-21T10:00:00Z"));

    @Test
    void skipsPreviouslySentReminderForSameSessionTime() {
        when(jdbc.queryForObject(contains("SELECT COUNT(*)"), eq(Integer.class), any(), any(), any()))
                .thenReturn(1);
        adapter.sendOnce(user, session);
        verifyNoInteractions(notifications);
    }

    @Test
    void notifiesWithSessionReferenceWhenNotSent() {
        when(jdbc.queryForObject(contains("SELECT COUNT(*)"), eq(Integer.class), any(), any(), any()))
                .thenReturn(0);
        adapter.sendOnce(user, session);
        verify(notifications).create(eq(user), eq(NotificationEventType.SESSION_REMINDER), anyString(),
                contains("2026-10-21T10:00:00Z"), eq("MENTOR_SESSION"), eq(session.sessionId()));
    }
}
