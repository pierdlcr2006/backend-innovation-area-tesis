package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CreateProjectRequest(
        @Schema(description = "Nombre público del proyecto.", example = "Monitoreo inteligente de cultivos")
        @NotBlank @Size(max = 180) String name,
        @Schema(description = "Descripción del problema y la solución propuesta.")
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 1200) String executiveSummary,
        @Schema(description = "Código de una línea de innovación activa.", example = "AGROTEC")
        @NotBlank @Size(max = 80) String innovationLineCode,
        @Schema(description = "Visibilidad del proyecto: INTERNAL o PUBLIC; por defecto INTERNAL.", example = "INTERNAL")
        @Size(max = 30) String visibility,
        @NotBlank @Size(max = 40) String campusCode,
        @NotBlank @Size(max = 40) String careerCode,
        @Schema(description = "Fecha prevista de inicio; debe ser anterior o igual a endDate.")
        LocalDate startDate,
        @Schema(description = "Fecha prevista de fin; debe ser posterior o igual a startDate.")
        LocalDate endDate,
        Set<@Size(max = 40) String> tags
) {
}
