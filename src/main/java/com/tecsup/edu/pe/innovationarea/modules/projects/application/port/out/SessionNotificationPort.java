package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public interface SessionNotificationPort {
    void closed(UUID sessionId, Set<UUID> recipientIds, String projectName, boolean cancelled);

    void scheduled(UUID projectId, UUID sessionId, Set<UUID> recipientIds, String projectName,
                   Instant startsAt, boolean rescheduled);
}
