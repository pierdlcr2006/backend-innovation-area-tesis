package com.tecsup.edu.pe.innovationarea.modules.notifications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in.NotificationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPreferencePort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationPushPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out.NotificationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService implements NotificationUseCase {

    private final NotificationRepositoryPort notifications;
    private final NotificationPreferencePort preferences;
    private final NotificationPushPort push;
    private final Clock clock;

    public NotificationService(NotificationRepositoryPort notifications, NotificationPreferencePort preferences,
                               NotificationPushPort push, Clock clock) {
        this.notifications = notifications;
        this.preferences = preferences;
        this.push = push;
        this.clock = clock;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Notification> create(UUID userId, NotificationEventType eventType, String title, String body,
                                         String referenceType, UUID referenceId) {
        if (!preferences.enabled(userId, eventType)) {
            return Optional.empty();
        }
        Notification notification = new Notification(UUID.randomUUID(), userId, eventType, limit(title, 180),
                limit(body, 2000), referenceType, referenceId, null, null, clock.instant());
        notifications.create(notification);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    push.publish(notification);
                }
            });
        } else {
            push.publish(notification);
        }
        return Optional.of(notification);
    }

    @Override
    public NotificationPage center(UUID userId, Boolean read, int page, int size) {
        validatePage(page, size);
        return notifications.page(userId, false, read, page, size);
    }

    @Override
    public NotificationPage history(UUID userId, int page, int size) {
        validatePage(page, size);
        return notifications.page(userId, true, null, page, size);
    }

    @Override
    public void markRead(UUID id, UUID userId) {
        if (!notifications.markRead(id, userId, clock.instant())) {
            throw new ResourceNotFoundException("NOTIFICATION_NOT_FOUND", "No se encontró un aviso propio con ese identificador");
        }
    }

    @Override
    public int markAllRead(UUID userId) {
        return notifications.markAllRead(userId, clock.instant());
    }

    @Override
    public void archive(UUID id, UUID userId) {
        if (!notifications.archive(id, userId, clock.instant())) {
            throw new ResourceNotFoundException("NOTIFICATION_NOT_FOUND", "No se encontró un aviso activo propio con ese identificador");
        }
    }

    @Override
    public List<NotificationPreference> preferences(UUID userId) {
        Map<NotificationEventType, Boolean> saved = preferences.list(userId).stream()
                .collect(Collectors.toMap(NotificationPreference::eventType, NotificationPreference::enabled));
        return Arrays.stream(NotificationEventType.values())
                .map(type -> new NotificationPreference(type, saved.getOrDefault(type, true))).toList();
    }

    @Override
    public void setPreference(UUID userId, NotificationEventType eventType, boolean enabled) {
        preferences.set(userId, eventType, enabled, clock.instant());
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("NOTIFICATION_PAGE_INVALID", "La página debe ser no negativa y el tamaño debe estar entre 1 y 100");
        }
    }

    private String limit(String value, int max) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("NOTIFICATION_TEXT_REQUIRED", "El título y el mensaje son obligatorios");
        }
        String trimmed = value.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }
}
