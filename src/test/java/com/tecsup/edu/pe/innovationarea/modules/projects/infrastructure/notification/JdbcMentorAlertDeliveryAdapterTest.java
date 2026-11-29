package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorAlertResult;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class JdbcMentorAlertDeliveryAdapterTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final NotificationUseCase notifications = mock(NotificationUseCase.class);
    private final JdbcMentorAlertDeliveryAdapter adapter = new JdbcMentorAlertDeliveryAdapter(jdbc, notifications);
    private final UUID mentor = UUID.randomUUID();
    private final UUID project = UUID.randomUUID();
    private final MentorAlertResult alert = new MentorAlertResult(project, "Proyecto",
            MentorAlertResult.Type.OVERDUE_STAGE, MentorAlertResult.Severity.HIGH, 3,
            "El proyecto tiene un hito vencido.");

    @Test
    void doesNotRepeatAnAlertAlreadySentThatDay() {
        when(jdbc.queryForObject(contains("SELECT COUNT(*)"), eq(Integer.class), any(), any(), any(), any()))
                .thenReturn(1);
        adapter.sendOnce(mentor, alert, LocalDate.parse("2026-10-20"));
        verifyNoInteractions(notifications);
    }

    @Test
    void sendsProjectReferenceWhenNoPriorNotificationExists() {
        when(jdbc.queryForObject(contains("SELECT COUNT(*)"), eq(Integer.class), any(), any(), any(), any()))
                .thenReturn(0);
        adapter.sendOnce(mentor, alert, LocalDate.parse("2026-10-20"));
        verify(notifications).create(eq(mentor), eq(NotificationEventType.PROJECT_DELAY_ALERT), anyString(),
                contains("Proyecto"), eq("PROJECT"), eq(project));
    }
}
