package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateInnovationEventRequest(
        @Schema(
                description = "Institutional event type.",
                example = "PITCH_COMPETITION",
                allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"}
        )
        @NotBlank @Size(max = 40) String type,
        @NotBlank @Size(max = 180) String name,
        @Size(max = 1200) String description
) {
}
