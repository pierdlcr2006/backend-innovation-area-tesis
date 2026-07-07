package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.query;

import java.util.UUID;

public record SearchChallengesQuery(
        UUID eventId,
        UUID editionId,
        String status,
        String period,
        Integer year,
        String innovationLineCode,
        boolean activeOnly,
        boolean includePast,
        String search,
        int page,
        int size,
        String sort
) {
}
