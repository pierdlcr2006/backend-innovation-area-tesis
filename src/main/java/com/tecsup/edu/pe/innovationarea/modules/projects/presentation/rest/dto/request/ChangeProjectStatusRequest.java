package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeProjectStatusRequest(
        @Schema(description = "Estado destino: DRAFT, SUBMITTED, IN_REVIEW, APPROVED, REJECTED, INCUBATION, COMPLETED o ARCHIVED.", example = "SUBMITTED")
        @NotBlank @Size(max = 30) String status,
        @Schema(description = "Motivo del cambio, visible en la línea de tiempo del proyecto.", example = "La propuesta cumple los criterios de revisión")
        @Size(max = 500) String reason
) {
}
