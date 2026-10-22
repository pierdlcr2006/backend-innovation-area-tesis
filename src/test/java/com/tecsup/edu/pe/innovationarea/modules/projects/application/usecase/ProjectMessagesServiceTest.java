package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ProjectMessageUpload;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectFeedbackRecipientPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageAttachmentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectMessageRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectAccessDeniedException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessage;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMessageAttachment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjectMessagesServiceTest {
    private final UUID projectId = UUID.randomUUID();
    private final UUID actorId = UUID.randomUUID();
    private final ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
    private final ProjectFeedbackRecipientPort teamMembers = mock(ProjectFeedbackRecipientPort.class);
    private final ProjectMessageRepositoryPort messages = mock(ProjectMessageRepositoryPort.class);
    private final ProjectMessageAttachmentStoragePort storage = mock(ProjectMessageAttachmentStoragePort.class);
    private final UserLookupPort users = mock(UserLookupPort.class);
    private final ProjectAuditPort audit = mock(ProjectAuditPort.class);
    private final ProjectEventPublisherPort events = mock(ProjectEventPublisherPort.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-21T12:00:00Z"), ZoneOffset.UTC);
    private final ProjectMessagesService service = new ProjectMessagesService(projects, teamMembers, messages, storage,
            users, audit, events, clock);

    @Test
    void activeTeamMemberCanSendAndDownloadPrivateAttachment() {
        Project project = mock(Project.class);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(project.members()).thenReturn(List.of());
        when(teamMembers.activeLinkedTeamMemberIds(projectId)).thenReturn(Set.of(actorId));
        when(storage.store(any(), any(), any(), any())).thenReturn(projectId + "/private.pdf");
        when(messages.save(any())).thenAnswer(call -> call.getArgument(0));
        byte[] bytes = "%PDF".getBytes(StandardCharsets.UTF_8);

        ProjectMessage sent = service.send(projectId, actorId, "  Revisar avance  ",
                List.of(new ProjectMessageUpload("reporte.pdf", "application/pdf", bytes)));

        assertThat(sent.body()).isEqualTo("Revisar avance");
        assertThat(sent.attachments()).hasSize(1);
        assertThat(sent.attachments().getFirst().storageKey()).isEqualTo(projectId + "/private.pdf");
        verify(audit).recordProjectUpdated(projectId, actorId);
        verify(events).publishProjectChanged(projectId, "PROJECT_MESSAGE_CREATED");

        when(messages.findById(projectId, sent.id())).thenReturn(Optional.of(sent));
        when(storage.read(projectId + "/private.pdf")).thenReturn(bytes);
        var downloaded = service.download(projectId, actorId, sent.id(), sent.attachments().getFirst().id());
        assertThat(downloaded.content()).isEqualTo(bytes);
        assertThat(downloaded.fileName()).isEqualTo("reporte.pdf");
    }

    @Test
    void teacherWhoIsNoLongerProjectMentorCannotReadEvenIfOnTeam() {
        Project project = mock(Project.class);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(users.isActiveTeacher(actorId)).thenReturn(true);
        when(project.hasActiveMember(new UserId(actorId), ProjectMemberRole.MENTOR)).thenReturn(false);
        when(teamMembers.activeLinkedTeamMemberIds(projectId)).thenReturn(Set.of(actorId));

        assertThatThrownBy(() -> service.list(projectId, actorId, null, 50))
                .isInstanceOf(ProjectAccessDeniedException.class);
        verify(messages, never()).list(any(), any(), any(int.class));
    }

    @Test
    void rollbackRemovesStoredAttachment() {
        Project project = mock(Project.class);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(project.members()).thenReturn(List.of());
        when(teamMembers.activeLinkedTeamMemberIds(projectId)).thenReturn(Set.of(actorId));
        when(storage.store(any(), any(), any(), any())).thenReturn(projectId + "/private.pdf");
        when(messages.save(any())).thenThrow(new IllegalStateException("database failure"));
        TransactionSynchronizationManager.initSynchronization();
        try {
            assertThatThrownBy(() -> service.send(projectId, actorId, "Adjunto",
                    List.of(new ProjectMessageUpload("reporte.pdf", "application/pdf", new byte[]{1}))))
                    .isInstanceOf(IllegalStateException.class);
            TransactionSynchronizationManager.getSynchronizations().forEach(
                    sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
            verify(storage).delete(projectId + "/private.pdf");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
