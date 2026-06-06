package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ApplicationMemberResponse(
        UUID id,
        UUID userId,
        Instant createdAt
) {
}
