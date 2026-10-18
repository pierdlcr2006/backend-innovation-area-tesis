package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePitchTeacherReferralApplicationRequest(
        @Schema(description = "Titulo de la propuesta referida", example = "Sistema de alerta temprana para talleres")
        @NotBlank @Size(max = 180)
        String title,
        @Schema(description = "Problema identificado", example = "Incidentes operativos detectados de forma tardia")
        @Size(max = 2000)
        String problem,
        @Schema(description = "Solucion propuesta", example = "Monitoreo preventivo mediante sensores")
        @NotBlank @Size(max = 3000)
        String solution,
        @Schema(description = "Impacto esperado")
        @Size(max = 2000)
        String expectedImpact,
        @Schema(description = "Codigo de sede", example = "LIMA")
        @NotBlank @Size(max = 40)
        String campusCode,
        @Schema(description = "Codigo de carrera", example = "ELECTRONICA")
        @Size(max = 80)
        String careerCode,
        @Schema(description = "Estudiantes registrados que forman el grupo referido. El primero sera el lider y postulante; el docente no se incluye.")
        List<@Valid ApplicationMemberRequest> members
) {
}
