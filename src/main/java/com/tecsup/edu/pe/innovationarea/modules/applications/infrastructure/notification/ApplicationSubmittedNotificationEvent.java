package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import java.util.UUID;

public record ApplicationSubmittedNotificationEvent(UUID applicationId, UUID actorId, String title, boolean resubmitted) { }
