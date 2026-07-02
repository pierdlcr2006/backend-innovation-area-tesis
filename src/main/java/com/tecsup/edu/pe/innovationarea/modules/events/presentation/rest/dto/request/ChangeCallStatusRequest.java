package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangeCallStatusRequest(
        @Schema(
                description = "Nuevo estado de la convocatoria. Transicion permitida: DRAFT -> OPEN -> CLOSED -> ARCHIVED.",
                example = "OPEN",
                allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}
        )
        @NotBlank String status
) {
}
