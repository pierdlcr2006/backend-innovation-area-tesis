package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.notification;

import java.util.UUID;

public record MentorAssignmentNotificationEvent(UUID projectId, UUID mentorUserId, String projectName) {
}
