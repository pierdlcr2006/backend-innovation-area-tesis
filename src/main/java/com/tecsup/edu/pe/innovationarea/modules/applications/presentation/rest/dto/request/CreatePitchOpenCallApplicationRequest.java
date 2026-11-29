package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreatePitchOpenCallApplicationRequest(
        @Schema(description = "Titulo de la propuesta", example = "Plataforma de eficiencia energetica")
        @NotBlank @Size(max = 180)
        String title,
        @Schema(description = "Problema que atiende la propuesta", example = "Consumo electrico sin trazabilidad en laboratorios")
        @Size(max = 2000)
        String problem,
        @Schema(description = "Solucion planteada", example = "Sensores y tablero de recomendaciones en tiempo real")
        @NotBlank @Size(max = 3000)
        String solution,
        @Schema(description = "Resultado o impacto esperado", example = "Reducir el consumo electrico en 15 por ciento")
        @Size(max = 2000)
        String expectedImpact,
        @Schema(description = "Codigo de sede", example = "LIMA")
        @NotBlank @Size(max = 40)
        String campusCode,
        @Schema(description = "Codigo de carrera", example = "SOFTWARE")
        @Size(max = 80)
        String careerCode,
        @Schema(description = "Integrantes registrados. El participante autenticado se agrega automaticamente.")
        List<@Valid ApplicationMemberRequest> members,
        @Schema(description = "Equipo activo liderado por el postulante y disponible para vincular. Reemplaza a members.")
        UUID teamId
) {
}
