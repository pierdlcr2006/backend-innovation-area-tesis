package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.UUID;
import java.util.Set;

public record MentorFeedbackNotificationEvent(UUID projectId, Set<UUID> recipientIds, String projectName) {
}
