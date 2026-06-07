package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UpdateProjectApplicationRequest(
        @NotBlank
        String title,
        String problem,
        @NotBlank
        String solution,
        String expectedImpact,
        @NotBlank
        String campusCode,
        String careerCode,
        @Schema(description = "Registered system users that participate in the application. The original applicant is always preserved automatically.")
        List<@Valid ApplicationMemberRequest> members
) {
}
