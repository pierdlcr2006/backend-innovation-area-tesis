package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateEventEditionCommand(
        UUID eventId,
        UUID editionId,
        String name,
        int year,
        String period,
        LocalDate startDate,
        LocalDate endDate,
        UUID actorId
) {
}
