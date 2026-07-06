package com.tecsup.edu.pe.innovationarea.modules.events.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangeCallStatusRequest(
        @Schema(
                description = "Nuevo estado de la convocatoria. Enum CallStatus: DRAFT, OPEN, CLOSED, ARCHIVED. Transicion permitida: DRAFT -> OPEN -> CLOSED -> ARCHIVED. Regla: una edicion solo puede tener una convocatoria OPEN a la vez.",
                example = "OPEN",
                allowableValues = {"DRAFT", "OPEN", "CLOSED", "ARCHIVED"}
        )
        @NotBlank String status
) {
}
