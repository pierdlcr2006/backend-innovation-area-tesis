package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ChallengeSummaryResult(
        UUID id,
        UUID editionId,
        String title,
        String description,
        String problemStatement,
        String expectedOutcome,
        String sponsor,
        String innovationLineCode,
        String status,
        EventEditionSummaryResult edition,
        UUID createdBy,
        EventUserSummaryResult createdByUser,
        UUID updatedBy,
        EventUserSummaryResult updatedByUser,
        Instant createdAt,
        Instant updatedAt
) {
}
