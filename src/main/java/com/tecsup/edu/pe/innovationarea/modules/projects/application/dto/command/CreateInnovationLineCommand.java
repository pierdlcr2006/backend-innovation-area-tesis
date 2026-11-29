package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record CreateInnovationLineCommand(
        String code,
        String name,
        String description,
        UUID actorId
) {
}
