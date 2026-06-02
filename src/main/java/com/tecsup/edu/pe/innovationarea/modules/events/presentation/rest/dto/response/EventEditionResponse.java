package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EventEditionResponse(
        UUID id,
        UUID eventId,
        String name,
        int year,
        String period,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
