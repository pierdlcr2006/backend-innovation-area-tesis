package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import java.util.Set;
import java.util.UUID;

public interface AccessAuditPort {
    void recordRoleCreated(String roleCode, Set<String> permissions, UUID actorId);

    void recordRoleUpdated(String roleCode, UUID actorId);

    void recordRoleStatusChanged(String roleCode, boolean active, UUID actorId);

    void recordRolePermissionsUpdated(String roleCode, Set<String> permissions, UUID actorId);
}
