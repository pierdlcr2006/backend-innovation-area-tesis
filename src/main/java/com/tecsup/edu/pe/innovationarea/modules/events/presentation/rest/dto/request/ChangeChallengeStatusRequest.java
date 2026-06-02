package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangeChallengeStatusRequest(
        @Schema(
                description = "Next challenge lifecycle status. Allowed transition: DRAFT -> OPEN -> CLOSED -> ARCHIVED.",
                example = "OPEN",
                allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}
        )
        @NotBlank String status
) {
}
