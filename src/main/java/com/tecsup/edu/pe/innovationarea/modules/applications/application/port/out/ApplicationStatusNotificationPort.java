package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.UUID;

public interface ApplicationStatusNotificationPort {

    void notifyReviewers(UUID applicationId, UUID actorId, String title, boolean resubmitted);

    void notifyReferrer(UUID applicationId, UUID recipientUserId, String title, String status, String comments);

    void notifyRecipient(UUID applicationId, UUID recipientUserId, String title, String status, String comments);
}
