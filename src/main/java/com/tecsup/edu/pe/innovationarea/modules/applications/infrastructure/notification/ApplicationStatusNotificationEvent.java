package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import java.util.UUID;

public record ApplicationStatusNotificationEvent(
        UUID applicationId,
        UUID applicantUserId,
        String title,
        String status,
        String comments
) {
}
