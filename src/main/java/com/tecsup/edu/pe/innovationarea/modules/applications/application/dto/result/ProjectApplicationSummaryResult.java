package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectApplicationSummaryResult(
        UUID id,
        String title,
        String originType,
        String status,
        String eventName,
        String editionName,
        String callTitle,
        String challengeTitle,
        String applicantName,
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String innovationLineCode,
        String campusCode,
        String careerCode,
        UUID applicantUserId,
        UUID teamId,
        UUID teacherReferrerUserId,
        int memberCount,
        int documentCount,
        Instant createdAt,
        Instant updatedAt,
        Instant submittedAt
) {
}
