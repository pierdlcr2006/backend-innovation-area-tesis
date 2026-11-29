package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command;

import java.util.UUID;

public record AssignRoleCommand(
        UUID userId,
        String roleCode,
        UUID actorId
) {
}
