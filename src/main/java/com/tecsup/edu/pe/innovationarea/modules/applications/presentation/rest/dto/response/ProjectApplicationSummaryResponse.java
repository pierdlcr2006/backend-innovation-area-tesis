package com.tecsup.edu.pe.innovationarea.modules.applications.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(description = "Fila enriquecida para listados e historial de postulaciones")
public record ProjectApplicationSummaryResponse(
        UUID id,
        String title,
        String originType,
        @Schema(description = "Estado actual del ciclo de vida", example = "SUBMITTED") String status,
        @Schema(description = "Nombre del evento", example = "Pitch Competition") String eventName,
        @Schema(description = "Nombre de la edicion", example = "Pitch Competition 2026-II") String editionName,
        @Schema(description = "Convocatoria asociada, si corresponde") String callTitle,
        @Schema(description = "Reto asociado, si corresponde") String challengeTitle,
        @Schema(description = "Nombre completo del postulante") String applicantName,
        UUID eventEditionId,
        UUID callId,
        UUID challengeId,
        String innovationLineCode,
        String campusCode,
        String careerCode,
        UUID applicantUserId,
        UUID teamId,
        UUID teacherReferrerUserId,
        int memberCount,
        int documentCount,
        Instant createdAt,
        Instant updatedAt,
        Instant submittedAt,
        @Schema(description = "Acciones que la interfaz puede habilitar segun el estado",
                example = "[\"VIEW\", \"EDIT\", \"WITHDRAW\", \"ATTACH_DOCUMENT\"]")
        List<String> availableActions
) {
}
