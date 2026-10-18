package com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.notifications.application.dto.NotificationPage;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.Notification;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepositoryPort {

    void create(Notification notification);

    NotificationPage page(UUID userId, boolean includeArchived, Boolean read, int page, int size);

    boolean markRead(UUID id, UUID userId, Instant now);

    int markAllRead(UUID userId, Instant now);

    boolean archive(UUID id, UUID userId, Instant now);
}
