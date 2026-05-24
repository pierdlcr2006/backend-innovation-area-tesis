package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface ProjectAuditPort {

    void recordProjectCreated(UUID projectId, UUID actorId);

    void recordProjectUpdated(UUID projectId, UUID actorId);

    void recordProjectStatusChanged(UUID projectId, String status, UUID actorId);

    void recordProjectDeleted(UUID projectId, UUID actorId);
}
