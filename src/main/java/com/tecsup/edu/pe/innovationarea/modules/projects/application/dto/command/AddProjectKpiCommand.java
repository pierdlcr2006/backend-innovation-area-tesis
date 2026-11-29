package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record AddProjectKpiCommand(
        UUID projectId,
        String code,
        String name,
        String value,
        UUID actorId
) {
}
