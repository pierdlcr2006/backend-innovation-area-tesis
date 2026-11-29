package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record CreateProjectCommand(
        String name,
        String description,
        String executiveSummary,
        String innovationLineCode,
        String visibility,
        String campusCode,
        String careerCode,
        LocalDate startDate,
        LocalDate endDate,
        Set<String> tags,
        UUID actorId
) {
}
