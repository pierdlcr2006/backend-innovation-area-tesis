package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateInnovationChallengeApplicationRequest(
        @NotBlank
        String title,
        String problem,
        @NotBlank
        String solution,
        String expectedImpact,
        @NotBlank
        String campusCode,
        String careerCode,
        @Schema(description = "Registered system users that participate in the application. The authenticated applicant is added automatically and does not need to be sent here.")
        List<@Valid ApplicationMemberRequest> members
) {
}
