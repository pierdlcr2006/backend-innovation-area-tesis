package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record RemoveProjectMemberCommand(
        UUID projectId,
        UUID userId,
        UUID actorId
) {
}
