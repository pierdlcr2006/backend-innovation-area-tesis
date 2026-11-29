package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateInnovationEventRequest(
        @Schema(description = "Nombre visible del evento institucional.", example = "Pitch Competition")
        @NotBlank @Size(max = 180) String name,
        @Schema(description = "Descripcion publica o administrativa del evento.", example = "Competencia institucional para presentar proyectos de innovacion.")
        @Size(max = 1200) String description,
        @Schema(description = "Indica si el evento base sigue activo para nuevas ediciones.", example = "true")
        boolean active
) {
}
