package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Schema(description = "Resumen del docente calculado solo con sus mentorías activas")
public record MentorDashboardResponse(
        int activeProjects,
        List<UpcomingDeliveryResponse> upcomingDeliveries,
        List<OverdueAlertResponse> alerts,
        @Schema(description = "Sesiones programadas de las mentorías activas durante los próximos siete días") Integer upcomingSessions,
        @Schema(description = "No disponible hasta implementar evaluaciones del mentor en P2", nullable = true) Integer pendingEvaluations,
        @Schema(description = "Nombres de las métricas aún no implementadas; nunca se representan como cero") List<String> unavailableMetrics
) {
    public record UpcomingDeliveryResponse(UUID projectId, String projectName, LocalDate nextDueDate, int upcomingStages) {
    }

    public record OverdueAlertResponse(UUID projectId, String projectName, int overdueStages) {
    }
}
