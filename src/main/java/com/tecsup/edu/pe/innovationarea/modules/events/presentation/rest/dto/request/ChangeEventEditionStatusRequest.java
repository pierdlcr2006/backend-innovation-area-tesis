package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangeEventEditionStatusRequest(
        @Schema(
                description = "Next event edition lifecycle status. Allowed transition: DRAFT -> OPEN -> CLOSED -> ARCHIVED.",
                example = "OPEN",
                allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}
        )
        @NotBlank String status
) {
}
