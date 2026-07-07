package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query;

import java.time.LocalDate;
import java.util.UUID;

public record SearchCallsForApplicationsQuery(
        UUID eventId,
        UUID editionId,
        String eventType,
        String status,
        String period,
        Integer year,
        boolean activeOnly,
        boolean includePast,
        LocalDate fromDate,
        LocalDate toDate,
        String search,
        int page,
        int size,
        String sort
) {
}
