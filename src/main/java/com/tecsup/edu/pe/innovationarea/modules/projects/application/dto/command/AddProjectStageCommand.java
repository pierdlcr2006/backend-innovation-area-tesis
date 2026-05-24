package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.time.LocalDate;
import java.util.UUID;

public record AddProjectStageCommand(
        UUID projectId,
        String name,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        int orderIndex,
        UUID actorId
) {
}
