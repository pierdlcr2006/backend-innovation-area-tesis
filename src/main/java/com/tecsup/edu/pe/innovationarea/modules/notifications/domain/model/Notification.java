package com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Notification(
        UUID id,
        UUID userId,
        NotificationEventType eventType,
        String title,
        String body,
        String referenceType,
        UUID referenceId,
        Instant readAt,
        Instant archivedAt,
        Instant createdAt
) {
    public Notification {
        Objects.requireNonNull(id);
        Objects.requireNonNull(userId);
        Objects.requireNonNull(eventType);
        Objects.requireNonNull(title);
        Objects.requireNonNull(body);
        Objects.requireNonNull(createdAt);
    }

    public boolean read() {
        return readAt != null;
    }

    public boolean archived() {
        return archivedAt != null;
    }
}
