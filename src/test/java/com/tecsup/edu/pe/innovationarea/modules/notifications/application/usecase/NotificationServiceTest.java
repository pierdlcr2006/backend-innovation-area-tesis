package com.tecsup.edu.pe.innovationarea.modules.notifications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPreferencePort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPushPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private final NotificationRepositoryPort repository = mock(NotificationRepositoryPort.class);
    private final NotificationPreferencePort preferences = mock(NotificationPreferencePort.class);
    private final NotificationPushPort push = mock(NotificationPushPort.class);
    private final NotificationService service = new NotificationService(repository, preferences, push,
            Clock.fixed(Instant.parse("2026-10-17T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void disabledEventDoesNotCreateOrPush() {
        UUID userId = UUID.randomUUID();
        when(preferences.enabled(userId, NotificationEventType.TEAM_INVITATION)).thenReturn(false);

        assertThat(service.create(userId, NotificationEventType.TEAM_INVITATION, "Invitación", "Mensaje",
                "TEAM", UUID.randomUUID())).isEmpty();
        verify(repository, never()).create(any());
        verify(push, never()).publish(any());
    }

    @Test
    void enabledEventIsPersistedAndPushed() {
        UUID userId = UUID.randomUUID();
        when(preferences.enabled(userId, NotificationEventType.APPLICATION_STATUS)).thenReturn(true);

        Notification notification = service.create(userId, NotificationEventType.APPLICATION_STATUS,
                "Cambio", "Aceptada", "APPLICATION", UUID.randomUUID()).orElseThrow();

        assertThat(notification.userId()).isEqualTo(userId);
        verify(repository).create(notification);
        verify(push).publish(notification);
    }

    @Test
    void pushWaitsUntilNotificationTransactionCommits() {
        UUID userId = UUID.randomUUID();
        when(preferences.enabled(userId, NotificationEventType.TEAM_INVITATION)).thenReturn(true);
        TransactionSynchronizationManager.initSynchronization();
        try {
            Notification notification = service.create(userId, NotificationEventType.TEAM_INVITATION,
                    "Invitación", "Mensaje", "TEAM", UUID.randomUUID()).orElseThrow();
            verify(push, never()).publish(any());
            TransactionSynchronizationManager.getSynchronizations().forEach(synchronization -> synchronization.afterCommit());
            verify(push).publish(notification);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void defaultsUnconfiguredPreferencesAndRejectsForeignNotification() {
        UUID userId = UUID.randomUUID();
        when(preferences.list(userId)).thenReturn(List.of(new NotificationPreference(
                NotificationEventType.APPLICATION_STATUS, false)));
        when(repository.markRead(any(), any(), any())).thenReturn(false);

        assertThat(service.preferences(userId)).hasSize(NotificationEventType.values().length);
        assertThat(service.preferences(userId)).contains(new NotificationPreference(NotificationEventType.APPLICATION_STATUS, false));
        assertThat(service.preferences(userId)).contains(
                new NotificationPreference(NotificationEventType.MENTOR_ASSIGNED, true),
                new NotificationPreference(NotificationEventType.REFERRAL_STATUS, true),
                new NotificationPreference(NotificationEventType.SESSION_REMINDER, true));
        assertThatThrownBy(() -> service.markRead(UUID.randomUUID(), userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
