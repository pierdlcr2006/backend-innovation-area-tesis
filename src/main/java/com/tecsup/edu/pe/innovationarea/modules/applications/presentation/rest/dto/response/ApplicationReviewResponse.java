package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ApplicationReviewResponse(
        UUID id,
        UUID reviewerId,
        String decision,
        Integer score,
        String comments,
        Instant reviewedAt
) {
}
