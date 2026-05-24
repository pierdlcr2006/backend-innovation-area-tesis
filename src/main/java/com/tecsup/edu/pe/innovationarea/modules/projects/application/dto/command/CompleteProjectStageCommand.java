package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record CompleteProjectStageCommand(
        UUID projectId,
        UUID stageId,
        UUID actorId
) {
}
