package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface MentorFeedbackNotificationPort {

    void notifyOwner(UUID projectId, UUID ownerId, String projectName);
}
