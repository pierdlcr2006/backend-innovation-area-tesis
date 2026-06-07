package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateProjectApplicationRequest(
        @NotBlank
        String title,
        String problem,
        @NotBlank
        String solution,
        String expectedImpact,
        @NotBlank
        @Schema(
                description = "Application origin. OPEN_CALL: applicant enters through a published call. TEACHER_REFERRAL: teacher submits referred students and starts pre-selected. CHALLENGE: applicant responds to an innovation challenge.",
                allowableValues = {"OPEN_CALL", "TEACHER_REFERRAL", "CHALLENGE"},
                example = "OPEN_CALL"
        )
        String originType,
        @NotNull
        @Schema(description = "Open event edition receiving the application. Required for every application.")
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String innovationLineCode,
        @NotBlank
        String campusCode,
        String careerCode,
        UUID teacherReferrerUserId,
        @Schema(description = "Registered system users that participate in the application. The authenticated applicant is added automatically and does not need to be sent here.")
        List<@Valid ApplicationMemberRequest> members
) {
}
