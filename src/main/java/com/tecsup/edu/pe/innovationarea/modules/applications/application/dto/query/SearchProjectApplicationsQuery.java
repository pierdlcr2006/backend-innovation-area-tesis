package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query;

import java.util.UUID;

public record SearchProjectApplicationsQuery(
        String q,
        String status,
        String originType,
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String campusCode,
        String innovationLineCode,
        int page,
        int size
) {
}
