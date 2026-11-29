package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationProjectConversionPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.AddProjectMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateProjectCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.AddProjectMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateProjectUseCase;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ConvertApplicationToProjectServiceTest {
    private final UUID applicationId = UUID.randomUUID();
    private final UUID applicant = UUID.randomUUID();
    private final UUID member = UUID.randomUUID();
    private final UUID actor = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-11-28T13:00:00Z");
    private final ApplicationProjectConversionPort conversions = mock(ApplicationProjectConversionPort.class);
    private final ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
    private final CreateProjectUseCase projects = mock(CreateProjectUseCase.class);
    private final AddProjectMemberUseCase membership = mock(AddProjectMemberUseCase.class);
    private final ApplicationStatusNotificationPort notifications = mock(ApplicationStatusNotificationPort.class);
    private final ConvertApplicationToProjectService service = new ConvertApplicationToProjectService(
            conversions, applications, projects, membership, notifications, Clock.fixed(now, ZoneOffset.UTC));
    private final CreateProjectCommand command = new CreateProjectCommand("Riego", "Solución", null,
            "SUSTAINABILITY", "INTERNAL", "LIMA", "SOFTWARE", null, null, Set.of(), actor);

    @Test
    void createsOnceAndPreservesApplicantAndMembers() {
        var application = application(ApplicationStatus.ACCEPTED);
        var project = new ProjectResult(projectId, "Riego", "Solución", null, UUID.randomUUID(), "DRAFT",
                "INTERNAL", "LIMA", "SOFTWARE", null, null, 0, Set.of(), false, actor, actor, now, now,
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        when(conversions.lockApplication(applicationId)).thenReturn(true);
        when(conversions.findProjectId(applicationId)).thenReturn(Optional.empty()).thenReturn(Optional.of(projectId));
        when(applications.findById(applicationId)).thenReturn(Optional.of(application));
        when(projects.create(command)).thenReturn(project);

        assertEquals(projectId, service.convert(applicationId, command));
        assertEquals(projectId, service.convert(applicationId, command));
        assertEquals(ApplicationStatus.CONVERTED_TO_PROJECT, application.status());
        verify(projects).create(command);
        verify(conversions).link(applicationId, projectId, actor, now);
        verify(membership).addMember(new AddProjectMemberCommand(projectId, applicant, "OWNER", actor));
        verify(membership).addMember(new AddProjectMemberCommand(projectId, member, "MEMBER", actor));
        verifyNoMoreInteractions(membership);
        verify(notifications).notifyRecipient(applicationId, applicant, "Riego", "CONVERTED_TO_PROJECT", null);
    }

    @Test
    void cannotConvertPendingApplications() {
        when(conversions.lockApplication(applicationId)).thenReturn(true);
        when(conversions.findProjectId(applicationId)).thenReturn(Optional.empty());
        when(applications.findById(applicationId)).thenReturn(Optional.of(application(ApplicationStatus.SUBMITTED)));

        var error = assertThrows(BusinessException.class, () -> service.convert(applicationId, command));
        assertEquals("APPLICATION_CONVERSION_REQUIRES_ACCEPTANCE", error.code());
        verifyNoInteractions(projects, membership, notifications);
    }

    private ProjectApplication application(ApplicationStatus status) {
        return new ProjectApplication(applicationId, "Riego", null, "Solución", null, ApplicationOriginType.OPEN_CALL,
                status, UUID.randomUUID(), UUID.randomUUID(), null, "SUSTAINABILITY", "LIMA", "SOFTWARE",
                applicant, null, applicant, actor, now, now, now,
                List.of(ApplicationMember.create(applicant, now), ApplicationMember.create(member, now)), List.of(), List.of());
    }
}
