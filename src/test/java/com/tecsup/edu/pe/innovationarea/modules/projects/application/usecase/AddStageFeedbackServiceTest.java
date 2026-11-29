package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddStageFeedbackCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UploadProjectDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AddStageFeedbackServiceTest {
    @Test
    void savesFeedbackForStageAndLinksStoredEvidence() {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID();
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        project.addStage("Hito 1", null, null, null, 0, new UserId(owner), now);
        UUID stageId = project.stages().getFirst().id();
        var projects = mock(ProjectRepositoryPort.class);
        var storage = mock(ProjectDocumentStoragePort.class);
        var recipients = mock(ProjectFeedbackRecipientPort.class);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(storage.store(any())).thenReturn(new ProjectDocumentStorageResult("evidencia.pdf",
                "/api/files/project-documents/evidencia.pdf", "application/pdf", 3));
        when(recipients.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of());
        var service = new AddStageFeedbackService(projects, storage, mock(ProjectAuditPort.class),
                mock(ProjectEventPublisherPort.class), mock(MentorFeedbackNotificationPort.class),
                recipients, Clock.fixed(now, ZoneOffset.UTC));
        var result = service.add(new AddStageFeedbackCommand(project.id().value(), stageId, mentor,
                "Revisar prototipo", List.of(new UploadProjectDocumentCommand(project.id().value(), "evidencia.pdf",
                "application/pdf", 3, "EVIDENCE", new ByteArrayInputStream(new byte[]{1, 2, 3}), mentor))));

        assertEquals(stageId, result.stageId());
        assertEquals(1, result.attachments().size());
        assertEquals(result.id(), result.attachments().getFirst().feedbackId());
        verify(projects).save(project);
    }

    @Test
    void rejectsMissingStageBeforeWritingFiles() {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID();
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        var projects = mock(ProjectRepositoryPort.class);
        var storage = mock(ProjectDocumentStoragePort.class);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        var service = new AddStageFeedbackService(projects, storage, mock(ProjectAuditPort.class),
                mock(ProjectEventPublisherPort.class), mock(MentorFeedbackNotificationPort.class),
                mock(ProjectFeedbackRecipientPort.class), Clock.fixed(now, ZoneOffset.UTC));
        assertThrows(RuntimeException.class, () -> service.add(new AddStageFeedbackCommand(project.id().value(),
                UUID.randomUUID(), mentor, "Comentario", List.of())));
        verifyNoInteractions(storage);
    }

    @Test
    void cleansStoredEvidenceIfProjectPersistenceFails() {
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID();
        var project = Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        project.addStage("Hito", null, null, null, 0, new UserId(owner), now);
        var projects = mock(ProjectRepositoryPort.class);
        var storage = mock(ProjectDocumentStoragePort.class);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(projects.save(project)).thenThrow(new IllegalStateException("falló la persistencia"));
        when(storage.store(any())).thenReturn(new ProjectDocumentStorageResult("evidencia.pdf", "url",
                "application/pdf", 3));
        var service = new AddStageFeedbackService(projects, storage, mock(ProjectAuditPort.class),
                mock(ProjectEventPublisherPort.class), mock(MentorFeedbackNotificationPort.class),
                mock(ProjectFeedbackRecipientPort.class), Clock.fixed(now, ZoneOffset.UTC));

        assertThrows(IllegalStateException.class, () -> service.add(new AddStageFeedbackCommand(project.id().value(),
                project.stages().getFirst().id(), mentor, "Comentario", List.of(new UploadProjectDocumentCommand(
                project.id().value(), "evidencia.pdf", "application/pdf", 3, "EVIDENCE",
                new ByteArrayInputStream(new byte[]{1, 2, 3}), mentor)))));
        verify(storage).delete(any(ProjectDocumentStorageDeleteRequest.class));
    }
}
