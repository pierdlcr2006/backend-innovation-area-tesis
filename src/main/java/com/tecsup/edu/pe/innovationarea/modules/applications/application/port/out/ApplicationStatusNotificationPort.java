package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.UUID;

public interface ApplicationStatusNotificationPort {

    void notifyRecipient(UUID applicationId, UUID recipientUserId, String title, String status, String comments);
}
