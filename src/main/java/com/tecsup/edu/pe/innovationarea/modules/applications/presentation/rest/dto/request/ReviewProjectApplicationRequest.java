package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ReviewProjectApplicationRequest(
        @NotBlank
        @Schema(
                description = "Review decision. UNDER_REVIEW starts formal evaluation, PRE_SELECTED keeps it shortlisted, ACCEPTED approves it, REJECTED closes it negatively.",
                allowableValues = {"UNDER_REVIEW", "PRE_SELECTED", "ACCEPTED", "REJECTED"},
                example = "UNDER_REVIEW"
        )
        String decision,
        @Min(0)
        @Max(100)
        Integer score,
        String comments
) {
}
