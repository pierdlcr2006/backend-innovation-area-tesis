package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import java.util.UUID;

public interface UserAuditPort {

    void recordUserCreated(UUID userId, UUID actorId);

    void recordUserUpdated(UUID userId, UUID actorId);

    void recordStatusChanged(UUID userId, String status, UUID actorId);

    void recordRoleAssigned(UUID userId, String roleCode, UUID actorId);

    void recordRoleRemoved(UUID userId, String roleCode, UUID actorId);
}
