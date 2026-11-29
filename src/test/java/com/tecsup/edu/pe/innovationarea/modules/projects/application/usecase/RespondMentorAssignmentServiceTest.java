package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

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

class RespondMentorAssignmentServiceTest {
    private final Instant now = Instant.parse("2026-10-20T10:00:00Z");

    @Test
    void acceptingGrantsActiveMentorAccess() {
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID();
        Project project = project(owner);
        var assignment = MentorAssignment.pending(project.id().value(), project.name(), mentor, owner, now);
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        var projects = mock(ProjectRepositoryPort.class);
        when(assignments.findPendingByProjectForUpdate(project.id().value())).thenReturn(Optional.of(assignment));
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        var result = service(assignments, projects).respond(project.id().value(), mentor, true);
        assertEquals(MentorAssignment.Status.ACCEPTED, result.status());
        assertTrue(project.hasActiveMember(new UserId(mentor), ProjectMemberRole.MENTOR));
        verify(projects).save(project);
        verify(assignments).save(result);
    }

    @Test
    void wrongTeacherCannotAcceptAndRejectionDoesNotGrantAccess() {
        UUID owner = UUID.randomUUID(), mentor = UUID.randomUUID();
        Project project = project(owner);
        var assignment = MentorAssignment.pending(project.id().value(), project.name(), mentor, owner, now);
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        var projects = mock(ProjectRepositoryPort.class);
        when(assignments.findPendingByProjectForUpdate(project.id().value())).thenReturn(Optional.of(assignment));
        assertThrows(BusinessException.class, () -> service(assignments, projects)
                .respond(project.id().value(), UUID.randomUUID(), true));
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        var rejected = service(assignments, projects).respond(project.id().value(), mentor, false);
        assertEquals(MentorAssignment.Status.REJECTED, rejected.status());
        assertFalse(project.hasActiveMember(new UserId(mentor), ProjectMemberRole.MENTOR));
        verify(projects).save(project);
    }

    @Test
    void assignmentPageFiltersAndKeepsPendingFirst() {
        UUID mentor = UUID.randomUUID(), owner = UUID.randomUUID();
        var pending = MentorAssignment.pending(UUID.randomUUID(), "Energía circular", mentor, owner, now);
        var accepted = MentorAssignment.pending(UUID.randomUUID(), "Energía solar", mentor, owner, now.plusSeconds(1))
                .respond(mentor, true, now.plusSeconds(2));
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        when(assignments.findByMentor(mentor)).thenReturn(List.of(accepted, pending));
        var service = service(assignments, mock(ProjectRepositoryPort.class));

        var first = service.pageMine(mentor, "ENERGIA", null, null, 0, 1);
        assertEquals(List.of(pending), first.content());
        assertEquals(2, first.totalElements());
        assertEquals(List.of(accepted), service.pageMine(mentor, null, null, null, 1, 1).content());
        assertEquals(List.of(accepted), service.pageMine(mentor, null, MentorAssignment.Status.ACCEPTED, accepted.id(), 4, 1).content());
        assertTrue(service.pageMine(UUID.randomUUID(), null, null, accepted.id(), 0, 10).content().isEmpty());
        assertThrows(BusinessException.class, () -> service.pageMine(mentor, null, null, null, 0, 0));
    }

    @Test
    void projectPreviewRemainsAvailableAfterRejectionOnlyToTheAssignedTeacher() {
        UUID mentor = UUID.randomUUID(), owner = UUID.randomUUID();
        Project project = project(owner);
        var pending = MentorAssignment.pending(project.id().value(), project.name(), mentor, owner, now);
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        var projects = mock(ProjectRepositoryPort.class);
        when(assignments.findByMentor(mentor)).thenReturn(List.of(pending));
        when(projects.findById(project.id().value())).thenReturn(Optional.of(project));
        var service = service(assignments, projects);

        assertEquals(project.id().value(), service.projectDetail(mentor, pending.id()).projectId());
        assertThrows(BusinessException.class, () -> service.projectDetail(UUID.randomUUID(), pending.id()));

        when(assignments.findByMentor(mentor)).thenReturn(List.of(pending.respond(mentor, false, now)));
        assertEquals(project.id().value(), service.projectDetail(mentor, pending.id()).projectId());
        assertThrows(BusinessException.class, () -> service.projectDetail(UUID.randomUUID(), pending.id()));
    }

    private RespondMentorAssignmentService service(MentorAssignmentRepositoryPort assignments, ProjectRepositoryPort projects) {
        return new RespondMentorAssignmentService(assignments, projects, mock(ProjectAuditPort.class),
                mock(ProjectEventPublisherPort.class), Clock.fixed(now, ZoneOffset.UTC));
    }

    private Project project(UUID owner) {
        return Project.create(ProjectId.newId(), "Proyecto piloto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
    }
}
