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
        @Schema(description = "Entregables SUBMITTED pendientes de evaluación en mentorías activas") Integer pendingEvaluations,
        @Schema(description = "Nombres de métricas aún no implementadas; vacío cuando todas están disponibles") List<String> unavailableMetrics,
        MentorDashboardWorkResponse work
) {
    public record UpcomingDeliveryResponse(UUID projectId, String projectName, LocalDate nextDueDate, int upcomingStages) {
    }

    public record OverdueAlertResponse(UUID projectId, String projectName, int overdueStages) {
    }
}
