package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectApplicationResult(
        UUID id,
        String title,
        String problem,
        String solution,
        String expectedImpact,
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
        UUID createdBy,
        UUID updatedBy,
        Instant createdAt,
        Instant updatedAt,
        Instant submittedAt,
        List<ApplicationMemberResult> members,
        List<ApplicationDocumentResult> documents,
        List<ApplicationReviewResult> reviews
) {
}
