package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EventEditionSummaryResponse(
        UUID id,
        String name,
        int year,
        String period,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        EventEditionEventResponse event,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
