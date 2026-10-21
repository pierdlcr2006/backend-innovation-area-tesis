package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AssignProjectMentorCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectVisibility;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.InnovationLineId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AssignProjectMentorServiceTest {
    @Test
    void publishesMentorAssignmentAfterSavingProject() {
        UUID owner = UUID.randomUUID();
        UUID mentor = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-20T10:00:00Z");
        var project = Project.create(ProjectId.newId(), "Proyecto piloto", "Descripción", null,
                new InnovationLineId(UUID.randomUUID()), ProjectVisibility.INTERNAL,
                new CampusCode("LIMA"), new CareerCode("SOFTWARE"), null, null, Set.of(), new UserId(owner), now);
        var repository = mock(ProjectRepositoryPort.class);
        var users = mock(UserLookupPort.class);
        var audit = mock(ProjectAuditPort.class);
        var events = mock(ProjectEventPublisherPort.class);
        var notifications = mock(MentorAssignmentNotificationPort.class);
        var assignments = mock(MentorAssignmentRepositoryPort.class);
        when(users.existsActiveById(owner)).thenReturn(true);
        when(users.isActiveTeacher(mentor)).thenReturn(true);
        when(repository.findById(project.id().value())).thenReturn(Optional.of(project));
        when(assignments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = new AssignProjectMentorService(repository, users, audit, events, notifications, assignments,
                Clock.fixed(now, ZoneOffset.UTC)).assignMentor(
                        new AssignProjectMentorCommand(project.id().value(), mentor, owner));

        assertEquals(MentorAssignment.Status.PENDING, result.status());
        assertFalse(project.hasActiveMember(new UserId(mentor), com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.ProjectMemberRole.MENTOR));
        verify(notifications).notifyMentor(project.id().value(), mentor, "Proyecto piloto");
    }
}
