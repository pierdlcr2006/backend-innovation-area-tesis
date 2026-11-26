package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MentorDashboardResult(
        int activeProjects,
        List<UpcomingDelivery> upcomingDeliveries,
        List<OverdueAlert> alerts,
        Integer upcomingSessions,
        Integer pendingEvaluations,
        List<String> unavailableMetrics,
        MentorDashboardWorkResult work
) {
    public record UpcomingDelivery(UUID projectId, String projectName, LocalDate nextDueDate, int upcomingStages) {
    }

    public record OverdueAlert(UUID projectId, String projectName, int overdueStages) {
    }
}
