package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.MentorDashboardWorkResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MentorDashboardWorkResponse(
        NextSession nextSession,
        PendingEvaluation pendingEvaluation,
        PendingInvitation pendingInvitation,
        Milestone overdueMilestone,
        @Schema(description = "Hasta cinco hitos incompletos, ordenados por fecha límite") List<Milestone> upcomingMilestones
) {
    public static MentorDashboardWorkResponse from(MentorDashboardWorkResult work) {
        var session = work.nextSession();
        var evaluation = work.pendingEvaluation();
        var invitation = work.pendingInvitation();
        return new MentorDashboardWorkResponse(
                session == null ? null : new NextSession(session.id(), session.projectId(), session.projectName(),
                        session.startsAt(), session.modality()),
                evaluation == null ? null : new PendingEvaluation(evaluation.id(), evaluation.projectId(),
                        evaluation.projectName(), evaluation.stageName(), evaluation.submittedAt()),
                invitation == null ? null : new PendingInvitation(invitation.id(), invitation.projectName()),
                work.overdueMilestone() == null ? null : Milestone.from(work.overdueMilestone()),
                work.upcomingMilestones().stream().map(Milestone::from).toList());
    }

    public record NextSession(UUID id, UUID projectId, String projectName, Instant startsAt, String modality) {}

    public record PendingEvaluation(UUID id, UUID projectId, String projectName, String stageName, Instant submittedAt) {}

    public record PendingInvitation(UUID id, String projectName) {}

    public record Milestone(UUID id, UUID projectId, String projectName, String stageName, LocalDate dueDate) {
        private static Milestone from(MentorDashboardWorkResult.Milestone item) {
            return new Milestone(item.id(), item.projectId(), item.projectName(), item.stageName(), item.dueDate());
        }
    }
}
