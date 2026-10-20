package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Resumen de un proyecto asignado al docente como mentor activo")
public record MentorProjectOverviewResponse(
        UUID projectId,
        String projectName,
        String status,
        @Schema(description = "Porcentaje entero de hitos completados; cero cuando no hay hitos") int completedPercentage,
        int totalStages,
        int completedStages,
        int overdueStages,
        @Schema(description = "Hitos pendientes con fecha de fin entre hoy y los próximos siete días") int upcomingStages,
        LocalDate nextDueDate,
        String lastFeedback,
        Instant lastFeedbackAt,
        UUID teamId,
        String teamName,
        Instant updatedAt
) {
}
