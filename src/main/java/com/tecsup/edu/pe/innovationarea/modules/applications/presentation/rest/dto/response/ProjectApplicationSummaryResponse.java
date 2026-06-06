package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectApplicationSummaryResponse(
        UUID id,
        String title,
        String originType,
        String status,
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String innovationLineCode,
        String campusCode,
        String careerCode,
        UUID applicantUserId,
        UUID teacherReferrerUserId,
        int memberCount,
        int documentCount,
        Instant createdAt,
        Instant updatedAt,
        Instant submittedAt
) {
}
