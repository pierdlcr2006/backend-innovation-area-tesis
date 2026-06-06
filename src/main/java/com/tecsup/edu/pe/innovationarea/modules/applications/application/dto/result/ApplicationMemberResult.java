package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ApplicationMemberResult(
        UUID id,
        UUID userId,
        Instant createdAt
) {
}
