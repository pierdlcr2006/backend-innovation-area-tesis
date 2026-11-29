package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EventEditionResult(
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
