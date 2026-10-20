package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;
import java.util.Set;

public interface MentorFeedbackNotificationPort {

    void notifyParticipants(UUID projectId, Set<UUID> recipientIds, String projectName);
}
