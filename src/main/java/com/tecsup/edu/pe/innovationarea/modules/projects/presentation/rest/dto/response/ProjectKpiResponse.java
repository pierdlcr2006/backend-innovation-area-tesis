package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectKpiResponse(
        UUID id,
        String code,
        String name,
        String value,
        Instant measuredAt
) {
}
