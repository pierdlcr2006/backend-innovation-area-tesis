package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateInnovationChallengeApplicationRequest(
        @Schema(description = "Identificador del reto abierto al que postula. Es obligatorio cuando la edicion tiene mas de un reto OPEN.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
        UUID challengeId,
        @Schema(description = "Titulo de la postulacion.", example = "Sistema inteligente para laboratorios sostenibles")
        @NotBlank @Size(max = 180)
        String title,
        @Schema(description = "Problema identificado por el equipo postulante.", example = "Uso ineficiente de recursos en laboratorios.")
        @Size(max = 2000) String problem,
        @Schema(description = "Solucion propuesta por el equipo.", example = "Plataforma de monitoreo y recomendaciones para reducir desperdicios.")
        @NotBlank @Size(max = 3000)
        String solution,
        @Schema(description = "Impacto esperado de la propuesta.", example = "Reducir desperdicios y mejorar trazabilidad operativa.")
        @Size(max = 2000) String expectedImpact,
        @Schema(description = "Codigo de sede. Para el MVP se usa LIMA.", example = "LIMA")
        @NotBlank @Size(max = 40)
        String campusCode,
        @Schema(description = "Codigo de carrera relacionada.", example = "SOFTWARE")
        @Size(max = 80) String careerCode,
        @Schema(description = "Usuarios registrados que participan en la postulacion. El usuario autenticado se agrega automaticamente y no debe enviarse aqui.")
        List<@Valid ApplicationMemberRequest> members,
        @Schema(description = "Equipo activo liderado por el postulante y disponible para vincular. Reemplaza a members.")
        UUID teamId
) {
}
