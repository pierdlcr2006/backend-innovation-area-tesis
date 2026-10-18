package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out;

import java.util.UUID;

public interface ApplicationStatusNotificationPort {

    void notifyApplicant(UUID applicationId, UUID applicantUserId, String title, String status, String comments);
}
