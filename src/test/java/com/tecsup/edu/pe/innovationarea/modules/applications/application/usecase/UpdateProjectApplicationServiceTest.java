package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UpdateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateProjectApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-09-26T22:00:00Z");

    @Test
    void editsSubmittedApplicationAndRevalidatesTeamLimit() {
        UUID actorId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(users.existsActiveById(memberId)).thenReturn(true);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(events.findCallMaxTeamSize(application.callId())).thenReturn(Optional.of(2));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new UpdateProjectApplicationService(repository, users, events,
                Clock.fixed(NOW.plusSeconds(60), ZoneOffset.UTC));

        var result = service.update(command(application.id(), actorId, List.of(new ApplicationMemberCommand(memberId))));

        assertThat(result.title()).isEqualTo("Propuesta actualizada");
        assertThat(result.members()).hasSize(2);
        assertThat(result.status()).isEqualTo("SUBMITTED");
    }

    @Test
    void rejectsEditAfterApplicationEnteredReview() {
        UUID actorId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        application.markUnderReview(UUID.randomUUID(), "Inicio de revision", null, NOW.plusSeconds(1),
                new ApplicationLifecyclePolicy());
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        var service = new UpdateProjectApplicationService(repository, users, mock(ApplicationEventLookupPort.class),
                Clock.fixed(NOW.plusSeconds(60), ZoneOffset.UTC));

        assertThatThrownBy(() -> service.update(command(application.id(), actorId, List.of())))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_NOT_EDITABLE");

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsUpdatedTeamAboveCallLimit() {
        UUID actorId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(users.existsActiveById(memberId)).thenReturn(true);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(events.findCallMaxTeamSize(application.callId())).thenReturn(Optional.of(1));
        var service = new UpdateProjectApplicationService(repository, users, events,
                Clock.fixed(NOW.plusSeconds(60), ZoneOffset.UTC));

        assertThatThrownBy(() -> service.update(command(application.id(), actorId,
                List.of(new ApplicationMemberCommand(memberId)))))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_TEAM_SIZE_EXCEEDED");

        verify(repository, never()).save(any());
    }

    private UpdateProjectApplicationCommand command(UUID applicationId, UUID actorId,
                                                    List<ApplicationMemberCommand> members) {
        return new UpdateProjectApplicationCommand(applicationId, "Propuesta actualizada", "Problema",
                "Solucion actualizada", "Impacto", "LIMA", "SOFTWARE", members, actorId);
    }

    private ProjectApplication submittedApplication(UUID actorId) {
        ProjectApplication application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null,
                "LIMA", "SOFTWARE", actorId, null,
                List.of(ApplicationMember.create(actorId, NOW)), actorId, NOW);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, actorId, NOW);
        application.sendOnCreate(actorId, NOW, new ApplicationLifecyclePolicy());
        return application;
    }
}
