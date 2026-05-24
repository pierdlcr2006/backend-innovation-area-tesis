package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record ChangeProjectStatusCommand(
        UUID projectId,
        String status,
        String reason,
        UUID actorId
) {
}
