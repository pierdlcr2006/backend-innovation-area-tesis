package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.UUID;

public record MentorFeedbackNotificationEvent(UUID projectId, UUID ownerId, String projectName) {
}
