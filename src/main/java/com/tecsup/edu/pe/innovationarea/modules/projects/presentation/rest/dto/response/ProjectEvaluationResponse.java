package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProjectEvaluationResponse(
        UUID id,
        UUID reviewerId,
        BigDecimal score,
        String comments,
        Instant evaluatedAt
) {
}
