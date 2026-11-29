package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProjectEvaluationResult(
        UUID id,
        UUID reviewerId,
        BigDecimal score,
        String comments,
        Instant evaluatedAt
) {
}
