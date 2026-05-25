package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

import java.util.Set;
import java.util.UUID;

public record UpdateRolePermissionsCommand(
        String roleCode,
        Set<String> permissions,
        UUID actorId
) {
}
