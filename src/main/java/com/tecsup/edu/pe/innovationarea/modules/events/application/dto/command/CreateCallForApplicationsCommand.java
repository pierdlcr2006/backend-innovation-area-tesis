package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.time.LocalDate;
import java.util.UUID;

public record CreateCallForApplicationsCommand(
        UUID editionId,
        String title,
        String description,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        String rules,
        String requirements,
        Integer maxTeamSize,
        UUID actorId
) {
}
