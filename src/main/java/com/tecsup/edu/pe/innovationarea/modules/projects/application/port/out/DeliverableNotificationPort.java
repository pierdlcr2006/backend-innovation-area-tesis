package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.Set;
import java.util.UUID;

public interface DeliverableNotificationPort {
    void submitted(UUID projectId, UUID deliverableId, String projectName, Set<UUID> mentorIds);
    void evaluated(UUID projectId, UUID deliverableId, String projectName, Set<UUID> participantIds);
}
