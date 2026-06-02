package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.time.LocalDate;
import java.util.UUID;

public record CreateEventEditionCommand(
        UUID eventId,
        String name,
        int year,
        String period,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        UUID actorId
) {
}
