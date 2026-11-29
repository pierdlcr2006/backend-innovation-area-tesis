package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface ProjectEventPublisherPort {

    void publishProjectChanged(UUID projectId, String eventType);
    void mentorResponded(UUID projectId, UUID recipientId, String projectName, boolean accepted);
}
