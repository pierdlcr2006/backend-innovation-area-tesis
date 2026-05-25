package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import java.util.Set;
import java.util.UUID;

public interface AccessAuditPort {
    void recordRolePermissionsUpdated(String roleCode, Set<String> permissions, UUID actorId);
}
