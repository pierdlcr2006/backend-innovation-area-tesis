package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.EvaluateDeliverableCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ManageDeliverablesServiceTest {
    private final Instant now = Instant.parse("2026-10-20T10:00:00Z");
    private final UUID owner = UUID.randomUUID();
    private final UUID mentor = UUID.randomUUID();
    private final Project project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
            new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
            new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
    private final ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
    private final ProjectDeliverableRepositoryPort deliverables = mock(ProjectDeliverableRepositoryPort.class);
    private final ProjectRubricRepositoryPort rubrics = mock(ProjectRubricRepositoryPort.class);
    private final ProjectFeedbackRecipientPort teams = mock(ProjectFeedbackRecipientPort.class);
    private final DeliverableNotificationPort notifications = mock(DeliverableNotificationPort.class);
    private final ProjectAuditPort audit = mock(ProjectAuditPort.class);
    private final ManageDeliverablesService service = new ManageDeliverablesService(projects, deliverables,
            rubrics, teams, notifications, audit, Clock.fixed(now.plusSeconds(3600), ZoneOffset.UTC));

    @Test
    void listsPendingAndAllowsStudentToSubmitRegisteredDocument() {
        prepare();
        var pending = service.list(project.id().value());
        assertThat(pending).singleElement().satisfies(item -> {
            assertThat(item.status()).isEqualTo(ProjectDeliverable.Status.PENDING);
            assertThat(item.id()).isEqualTo(project.stages().getFirst().id());
        });
        UUID document = project.documents().getFirst().id().value();
        var submitted = service.submit(project.id().value(), project.stages().getFirst().id(), document, owner);
        assertThat(submitted.status()).isEqualTo(ProjectDeliverable.Status.SUBMITTED);
        assertThat(submitted.documentId()).isEqualTo(document);
        verify(notifications).submitted(eq(project.id().value()), eq(submitted.id()), eq(project.name()),
                eq(Set.of(mentor)));
    }

    @Test
    void rejectsOutsiderAndForeignDocument() {
        prepare();
        UUID stage = project.stages().getFirst().id();
        assertThatThrownBy(() -> service.submit(project.id().value(), stage, UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(BusinessException.class).hasMessageContaining("integrante activo");
        assertThatThrownBy(() -> service.submit(project.id().value(), stage, UUID.randomUUID(), owner))
                .isInstanceOf(BusinessException.class).hasMessageContaining("documento");
        verify(deliverables, never()).save(any());
    }

    @Test
    void mentorEvaluatesWithServerCalculatedScoreAndNotifiesTeam() {
        prepare();
        UUID stage = project.stages().getFirst().id();
        UUID document = project.documents().getFirst().id().value();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        var rubric = new ProjectRubric(ManageDeliverablesService.DEFAULT_RUBRIC_ID, "General", "Descripción", List.of(
                new ProjectRubric.Criterion(first, "Uno", null, 40, BigDecimal.TEN, 0),
                new ProjectRubric.Criterion(second, "Dos", null, 60, BigDecimal.TEN, 1)));
        when(rubrics.findById(rubric.id())).thenReturn(Optional.of(rubric));
        when(deliverables.findById(stage)).thenReturn(Optional.of(ProjectDeliverable.pending(stage, project.id().value())
                .submit(document, owner, now)));

        var result = service.evaluate(new EvaluateDeliverableCommand(project.id().value(), stage, mentor,
                rubric.id(), ProjectDeliverable.Status.APPROVED, "Buen trabajo",
                List.of(new ProjectRubric.Score(first, new BigDecimal("8"), null),
                        new ProjectRubric.Score(second, new BigDecimal("6"), null))));

        assertThat(result.totalScore()).isEqualByComparingTo("6.80");
        assertThat(result.documentId()).isEqualTo(document);
        verify(deliverables).saveEvaluation(result);
        verify(notifications).evaluated(eq(project.id().value()), eq(stage), eq(project.name()), eq(Set.of(owner)));
    }

    @Test
    void projectListIncludesLatestMentorEvaluationForParticipants() {
        prepare();
        UUID stage = project.stages().getFirst().id();
        UUID document = project.documents().getFirst().id().value();
        var reviewed = ProjectDeliverable.pending(stage, project.id().value()).submit(document, owner, now)
                .evaluate(ProjectDeliverable.Status.CHANGES_REQUESTED, now.plusSeconds(60));
        var evaluation = new DeliverableEvaluation(UUID.randomUUID(), stage, project.id().value(), document,
                1, mentor, ManageDeliverablesService.DEFAULT_RUBRIC_ID, new BigDecimal("5.00"),
                "Ajustar evidencia", ProjectDeliverable.Status.CHANGES_REQUESTED, List.of(), now.plusSeconds(60));
        when(deliverables.findByProject(project.id().value())).thenReturn(List.of(reviewed));
        when(deliverables.findLatestEvaluationsByProject(project.id().value())).thenReturn(Map.of(stage, evaluation));

        assertThat(service.list(project.id().value())).singleElement().satisfies(item -> {
            assertThat(item.status()).isEqualTo(ProjectDeliverable.Status.CHANGES_REQUESTED);
            assertThat(item.latestEvaluation().generalComment()).isEqualTo("Ajustar evidencia");
            assertThat(item.latestEvaluation().revision()).isEqualTo(1);
        });
    }

    private void prepare() {
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        project.addStage("Hito 1", "Descripción", null, null, 0, new UserId(owner), now);
        project.addDocument("evidencia.pdf", "local://evidencia.pdf", "application/pdf", 100,
                ProjectDocumentType.EVIDENCE, new UserId(owner), now);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(deliverables.findLatestEvaluationsByProject(project.id().value())).thenReturn(Map.of());
        when(teams.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of());
    }
}
