package com.tecsup.edu.pe.innovationarea.modules.applications.infrastructure.notification;

import java.util.UUID;

public record ApplicationStatusNotificationEvent(
        UUID applicationId,
        UUID recipientUserId,
        String title,
        String status,
        String comments,
        boolean referral
) {
    public ApplicationStatusNotificationEvent(UUID applicationId, UUID recipientUserId, String title,
                                              String status, String comments) {
        this(applicationId, recipientUserId, title, status, comments, false);
    }
}
