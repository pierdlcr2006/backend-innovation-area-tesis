package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

import java.util.Set;
import java.util.UUID;

public record CreateRoleCommand(
        String code,
        String name,
        String description,
        Set<String> permissions,
        UUID actorId
) {
}
