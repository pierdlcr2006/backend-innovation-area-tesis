package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

import java.util.UUID;

public record UpdateRoleCommand(
        String roleCode,
        String name,
        String description,
        UUID actorId
) {
}
