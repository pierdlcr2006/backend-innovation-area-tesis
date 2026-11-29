package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.event;

import java.util.UUID;

public record MentorAssignmentRespondedNotificationEvent(UUID projectId, UUID recipientId, String projectName, boolean accepted) { }
