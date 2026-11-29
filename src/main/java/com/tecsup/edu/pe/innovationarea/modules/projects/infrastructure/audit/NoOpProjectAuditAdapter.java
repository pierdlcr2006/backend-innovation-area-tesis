package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.audit;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpProjectAuditAdapter implements ProjectAuditPort {

    @Override
    public void recordProjectCreated(UUID projectId, UUID actorId) {
    }

    @Override
    public void recordProjectUpdated(UUID projectId, UUID actorId) {
    }

    @Override
    public void recordProjectStatusChanged(UUID projectId, String status, UUID actorId) {
    }

    @Override
    public void recordProjectDeleted(UUID projectId, UUID actorId) {
    }
}
