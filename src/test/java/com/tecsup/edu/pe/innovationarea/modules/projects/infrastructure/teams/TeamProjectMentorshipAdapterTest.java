package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.teams;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.MentorAssignmentRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.Project;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeamProjectMentorshipAdapterTest {
    private static final Instant NOW = Instant.parse("2026-10-21T12:00:00Z");

    @Test
    void acceptsTeacherAndSupersedesOtherOpenAssignments() {
        UUID projectId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        MentorAssignmentRepositoryPort assignments = mock(MentorAssignmentRepositoryPort.class);
        ProjectAuditPort audit = mock(ProjectAuditPort.class);
        ProjectEventPublisherPort events = mock(ProjectEventPublisherPort.class);
        Project project = mock(Project.class);
        when(users.isActiveTeacher(teacherId)).thenReturn(true);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
        when(project.createdBy()).thenReturn(new UserId(UUID.randomUUID()));

        adapter(projects, users, assignments, audit, events).acceptMentor(projectId, teacherId);

        verify(project).acceptMentor(new UserId(teacherId), NOW);
        verify(projects).save(project);
        verify(assignments).supersedeOpen(projectId);
        verify(audit).recordProjectUpdated(projectId, teacherId);
        verify(events).publishProjectChanged(projectId, "PROJECT_MENTOR_ACCEPTED");
        inOrder(assignments, projects).verify(assignments).findPendingByProjectForUpdate(projectId);
    }

    @Test
    void rejectsUserWithoutActiveTeacherRole() {
        UUID projectId = UUID.randomUUID();
        UUID invitedId = UUID.randomUUID();
        ProjectRepositoryPort projects = mock(ProjectRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        MentorAssignmentRepositoryPort assignments = mock(MentorAssignmentRepositoryPort.class);

        assertThatThrownBy(() -> adapter(projects, users, assignments,
                mock(ProjectAuditPort.class), mock(ProjectEventPublisherPort.class)).acceptMentor(projectId, invitedId))
                .isInstanceOf(BusinessException.class).extracting("code").isEqualTo("MENTOR_NOT_TEACHER");
        verify(projects, never()).save(any());
    }

    private static TeamProjectMentorshipAdapter adapter(ProjectRepositoryPort projects, UserLookupPort users,
                                                         MentorAssignmentRepositoryPort assignments, ProjectAuditPort audit,
                                                         ProjectEventPublisherPort events) {
        return new TeamProjectMentorshipAdapter(projects, users, assignments, audit, events,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }
}
