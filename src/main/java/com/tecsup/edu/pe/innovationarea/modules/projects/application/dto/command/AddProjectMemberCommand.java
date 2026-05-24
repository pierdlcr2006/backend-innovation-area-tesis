package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record AddProjectMemberCommand(
        UUID projectId,
        UUID userId,
        String role,
        UUID actorId
) {
}
