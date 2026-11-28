package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.ScheduleMentorSessionCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ManageMentorSessionsUseCase.Filter;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ManageMentorSessionsServiceTest {
    private final Instant now = Instant.parse("2026-10-20T10:00:00Z");
    private final UUID owner = UUID.randomUUID();
    private final UUID mentor = UUID.randomUUID();
    private final Project project = createProject();
    private final MentorSessionRepositoryPort sessions = mock(MentorSessionRepositoryPort.class);
    private final ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
    private final ProjectFeedbackRecipientPort team = mock(ProjectFeedbackRecipientPort.class);
    private final SessionNotificationPort notifications = mock(SessionNotificationPort.class);
    private final ProjectAuditPort audit = mock(ProjectAuditPort.class);
    private final ProjectDocumentStoragePort storage = mock(ProjectDocumentStoragePort.class);
    private final ManageMentorSessionsService service = new ManageMentorSessionsService(sessions, projects,
            team, notifications, audit, storage, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void schedulesOnlyActiveMentorAndNotifiesOwnerAndLinkedTeam() {
        prepareActiveMentor();
        UUID teammate = UUID.randomUUID();
        when(team.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of(teammate));
        var result = service.schedule(command(mentor));

        assertThat(result.status()).isEqualTo(MentorSession.Status.SCHEDULED);
        verify(sessions).lockMentor(mentor);
        verify(sessions).save(result);
        verify(notifications).scheduled(eq(project.id().value()), eq(result.id()), eq(Set.of(owner, teammate)),
                eq(project.name()), eq(result.startsAt()), eq(false));
    }

    @Test
    void rejectsOverlappingScheduleWithoutSavingOrNotifying() {
        prepareActiveMentor();
        when(sessions.overlaps(eq(mentor), any(), any(), isNull())).thenReturn(true);
        assertThatThrownBy(() -> service.schedule(command(mentor)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("otra sesión");
        verify(sessions, never()).save(any());
        verifyNoInteractions(notifications);
    }

    @Test
    void rejectsUnassignedTeacher() {
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        assertThatThrownBy(() -> service.schedule(command(mentor)))
                .isInstanceOf(BusinessException.class).hasMessageContaining("mentor activo");
        verifyNoInteractions(sessions);
    }

    @Test
    void pagesActionRequiredSessionsAndKeepsClosedMinutesAttachableOnce() {
        prepareActiveMentor();
        UUID projectId = project.id().value();
        var past = MentorSession.schedule(projectId, mentor, now.minusSeconds(3600), 30,
                MentorSession.Modality.ONLINE, "https://meet.example.test/sala", "Revisión", now.minusSeconds(7200));
        var done = past.revise(mentor, null, null, null, null, null, MentorSession.Status.DONE,
                null, "Acta", "Acuerdos", null, now);
        var future = MentorSession.schedule(projectId, mentor, now.plusSeconds(3600), 30,
                MentorSession.Modality.ONLINE, "https://meet.example.test/sala", "Futura", now);
        when(sessions.findByMentor(mentor, null, null)).thenReturn(List.of(past, future));
        var pending = service.pageMine(mentor, null, null, "revision", Filter.ACTION_REQUIRED, null, 0, 1);
        assertThat(pending.content()).singleElement().satisfies(row -> assertThat(row.session().id()).isEqualTo(past.id()));
        assertThat(service.pageMine(mentor, null, null, null, null, past.id(), 0, 1).page()).isEqualTo(1);
        var attached = done.attachMinutesDocument(mentor, UUID.randomUUID(), now);
        assertThat(attached.status()).isEqualTo(MentorSession.Status.DONE);
        assertThat(attached.minutesText()).isEqualTo("Acta");
        assertThatThrownBy(() -> attached.attachMinutesDocument(mentor, UUID.randomUUID(), now))
                .isInstanceOf(BusinessException.class);
    }

    private void prepareActiveMentor() {
        project.addMember(new UserId(mentor), ProjectMemberRole.MENTOR, new UserId(owner), now);
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        when(team.activeLinkedTeamMemberIds(project.id().value())).thenReturn(Set.of());
    }

    private ScheduleMentorSessionCommand command(UUID mentorId) {
        return new ScheduleMentorSessionCommand(project.id().value(), mentorId, now.plusSeconds(3600), 30,
                MentorSession.Modality.ONLINE, "https://meet.example.test/sala", "Avances");
    }

    private Project createProject() {
        return Project.create(ProjectId.newId(), "Proyecto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL, new CampusCode("LIMA"),
                new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
    }
}
