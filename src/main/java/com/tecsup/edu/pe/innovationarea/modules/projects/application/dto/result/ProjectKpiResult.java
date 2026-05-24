package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectKpiResult(
        UUID id,
        String code,
        String name,
        String value,
        Instant measuredAt
) {
}
