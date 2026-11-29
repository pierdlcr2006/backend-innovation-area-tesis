package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MentorDashboardWorkResult(
        NextSession nextSession,
        PendingEvaluation pendingEvaluation,
        PendingInvitation pendingInvitation,
        Milestone overdueMilestone,
        List<Milestone> upcomingMilestones
) {
    public record NextSession(UUID id, UUID projectId, String projectName, Instant startsAt, String modality) {}

    public record PendingEvaluation(UUID id, UUID projectId, String projectName, String stageName, Instant submittedAt) {}

    public record PendingInvitation(UUID id, String projectName) {}

    public record Milestone(UUID id, UUID projectId, String projectName, String stageName, LocalDate dueDate) {}
}
