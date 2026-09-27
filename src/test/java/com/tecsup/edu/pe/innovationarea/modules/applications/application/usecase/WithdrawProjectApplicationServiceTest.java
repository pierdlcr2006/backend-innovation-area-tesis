package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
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

class WithdrawProjectApplicationServiceTest {

    private static final Instant NOW = Instant.parse("2026-09-26T22:00:00Z");

    @Test
    void performsLogicalWithdrawalAndKeepsCompleteAggregate() {
        UUID actorId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = new WithdrawProjectApplicationService(repository, Clock.fixed(NOW.plusSeconds(30), ZoneOffset.UTC))
                .withdraw(new SubmitProjectApplicationCommand(application.id(), actorId));

        assertThat(result.status()).isEqualTo("WITHDRAWN");
        assertThat(result.members()).hasSize(1);
        assertThat(result.documents()).hasSize(1);
        verify(repository).save(application);
    }

    @Test
    void rejectsWithdrawalAfterReviewStarted() {
        UUID actorId = UUID.randomUUID();
        ProjectApplication application = submittedApplication(actorId);
        application.markUnderReview(UUID.randomUUID(), null, null, NOW.plusSeconds(1),
                new ApplicationLifecyclePolicy());
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> new WithdrawProjectApplicationService(repository, Clock.systemUTC())
                .withdraw(new SubmitProjectApplicationCommand(application.id(), actorId)))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_INVALID_STATUS_TRANSITION");

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsWithdrawalByAnotherUser() {
        ProjectApplication application = submittedApplication(UUID.randomUUID());
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> new WithdrawProjectApplicationService(repository, Clock.systemUTC())
                .withdraw(new SubmitProjectApplicationCommand(application.id(), UUID.randomUUID())))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_FORBIDDEN");

        verify(repository, never()).save(any());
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
