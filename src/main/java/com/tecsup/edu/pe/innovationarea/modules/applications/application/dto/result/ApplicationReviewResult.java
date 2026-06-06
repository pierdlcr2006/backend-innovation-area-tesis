package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ApplicationReviewResult(
        UUID id,
        UUID reviewerId,
        String decision,
        Integer score,
        String comments,
        Instant reviewedAt
) {
}
