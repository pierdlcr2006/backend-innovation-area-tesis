package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record SessionScheduledNotificationEvent(UUID projectId, UUID sessionId, Set<UUID> recipientIds,
                                                String projectName, Instant startsAt, boolean rescheduled) {
}
