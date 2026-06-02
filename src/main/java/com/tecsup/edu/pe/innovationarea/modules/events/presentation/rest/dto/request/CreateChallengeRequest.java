package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChallengeRequest(
        @NotBlank @Size(max = 180) String title,
        @Size(max = 1200) String description,
        @NotBlank String problemStatement,
        String expectedOutcome,
        @Size(max = 180) String sponsor,
        @Size(max = 80) String innovationLineCode,
        @Schema(
                description = "Initial challenge lifecycle status. Only DRAFT is allowed on creation; use PATCH /status for transitions.",
                example = "DRAFT",
                allowableValues = {"DRAFT"}
        )
        @Size(max = 30) String status
) {
}
