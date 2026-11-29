package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.Set;
import java.util.UUID;

public record SessionClosedNotificationEvent(UUID sessionId, Set<UUID> recipientIds, String projectName, boolean cancelled) { }
