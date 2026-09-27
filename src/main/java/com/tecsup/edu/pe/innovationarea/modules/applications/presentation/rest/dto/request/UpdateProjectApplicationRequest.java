package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateProjectApplicationRequest(
        @Schema(description = "Titulo actualizado de la propuesta", example = "Plataforma de eficiencia energetica mejorada")
        @NotBlank @Size(max = 180)
        String title,
        @Schema(description = "Problema que atiende la propuesta")
        @Size(max = 2000) String problem,
        @Schema(description = "Solucion actualizada")
        @NotBlank @Size(max = 3000)
        String solution,
        @Schema(description = "Impacto esperado")
        @Size(max = 2000) String expectedImpact,
        @Schema(description = "Codigo de sede", example = "LIMA")
        @NotBlank @Size(max = 40)
        String campusCode,
        @Schema(description = "Codigo de carrera", example = "SOFTWARE")
        @Size(max = 80) String careerCode,
        @Schema(description = "Usuarios registrados que integran el equipo. El postulante original siempre se conserva automaticamente.")
        List<@Valid ApplicationMemberRequest> members
) {
}
