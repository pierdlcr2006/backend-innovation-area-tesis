package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.audit;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
public class NoOpAccessAuditAdapter implements AccessAuditPort {

    @Override
    public void recordRolePermissionsUpdated(String roleCode, Set<String> permissions, UUID actorId) {
        // Reserved for future institutional audit/outbox integration.
    }
}
