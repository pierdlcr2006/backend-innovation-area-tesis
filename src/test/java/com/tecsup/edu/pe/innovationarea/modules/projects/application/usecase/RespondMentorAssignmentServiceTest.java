package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.*;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.*;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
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
