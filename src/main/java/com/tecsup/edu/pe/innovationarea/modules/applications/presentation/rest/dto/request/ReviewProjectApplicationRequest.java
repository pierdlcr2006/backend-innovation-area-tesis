package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReviewProjectApplicationRequest(
        @NotBlank
        @Schema(
                description = "Decision de revision. OBSERVED solicita correcciones y exige un comentario; UNDER_REVIEW inicia la evaluacion; PRE_SELECTED, ACCEPTED y REJECTED resuelven el resultado.",
                allowableValues = {"UNDER_REVIEW", "OBSERVED", "PRE_SELECTED", "ACCEPTED", "REJECTED"},
                example = "UNDER_REVIEW"
        )
        String decision,
        @Min(0)
        @Max(100)
        Integer score,
        @Schema(description = "Comentario de revision. Obligatorio para OBSERVED; maximo 2000 caracteres.",
                example = "Adjunta la evidencia del impacto esperado antes de reenviar.")
        @Size(max = 2000)
        String comments
) {
}
