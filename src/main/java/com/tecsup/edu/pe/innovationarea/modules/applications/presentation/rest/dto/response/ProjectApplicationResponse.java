package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ProjectApplicationResponse(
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
        List<ApplicationMemberResponse> members,
        List<ApplicationDocumentResponse> documents,
        List<ApplicationReviewResponse> reviews
) {
}
