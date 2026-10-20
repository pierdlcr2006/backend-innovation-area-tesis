package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MentorProjectOverviewResult(
        UUID projectId,
        String projectName,
        String status,
        int completedPercentage,
        int totalStages,
        int completedStages,
        int overdueStages,
        int upcomingStages,
        LocalDate nextDueDate,
        String lastFeedback,
        Instant lastFeedbackAt,
        UUID teamId,
        String teamName,
        Instant updatedAt
) {
}
