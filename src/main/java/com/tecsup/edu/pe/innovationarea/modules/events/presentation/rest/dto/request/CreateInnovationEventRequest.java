package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateInnovationEventRequest(
        @Schema(
                description = "Tipo de evento institucional. Define las reglas de negocio del evento y no se edita posteriormente.",
                example = "PITCH_COMPETITION",
                allowableValues = {"PITCH_COMPETITION", "INNOVATION_CHALLENGE"}
        )
        @NotBlank @Size(max = 40) String type,
        @Schema(description = "Nombre visible del evento.", example = "Pitch Competition")
        @NotBlank @Size(max = 180) String name,
        @Schema(description = "Descripcion publica o administrativa del evento.", example = "Evento institucional para propuestas de innovacion.")
        @Size(max = 1200) String description
) {
}
