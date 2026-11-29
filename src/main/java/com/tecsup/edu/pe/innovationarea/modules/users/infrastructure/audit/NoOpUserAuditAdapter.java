package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.audit;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NoOpUserAuditAdapter implements UserAuditPort {

    @Override
    public void recordUserCreated(UUID userId, UUID actorId) {
    }

    @Override
    public void recordUserUpdated(UUID userId, UUID actorId) {
    }

    @Override
    public void recordStatusChanged(UUID userId, String status, UUID actorId) {
    }

    @Override
    public void recordRoleAssigned(UUID userId, String roleCode, UUID actorId) {
    }

    @Override
    public void recordRoleRemoved(UUID userId, String roleCode, UUID actorId) {
    }
}
