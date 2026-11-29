package com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationUseCase {

    Optional<Notification> create(UUID userId, NotificationEventType eventType, String title, String body,
                        String referenceType, UUID referenceId);

    NotificationPage center(UUID userId, Boolean read, int page, int size);

    NotificationPage history(UUID userId, int page, int size);

    void markRead(UUID id, UUID userId);

    int markAllRead(UUID userId);

    void archive(UUID id, UUID userId);

    List<NotificationPreference> preferences(UUID userId);

    void setPreference(UUID userId, NotificationEventType eventType, boolean enabled);
}
