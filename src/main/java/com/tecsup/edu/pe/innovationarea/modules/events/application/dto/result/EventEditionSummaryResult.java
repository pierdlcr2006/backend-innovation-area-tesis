package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record EventEditionSummaryResult(
        UUID id,
        String name,
        int year,
        String period,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        EventEditionEventResult event,
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt
) {
}
