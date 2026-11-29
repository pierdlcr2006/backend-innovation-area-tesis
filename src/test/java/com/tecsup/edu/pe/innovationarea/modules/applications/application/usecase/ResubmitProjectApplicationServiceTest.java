package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationMember;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ProjectApplication;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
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

class ResubmitProjectApplicationServiceTest {

    @Test
    void resubmitsOnlyAfterApplicantCorrectsObservedApplication() {
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        UUID applicantId = UUID.randomUUID();
        UUID reviewerId = UUID.randomUUID();
        ProjectApplication application = application(applicantId, reviewerId, now);
        ProjectApplicationRepositoryPort repository = mock(ProjectApplicationRepositoryPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(repository.findById(application.id())).thenReturn(Optional.of(application));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(users.existsActiveById(applicantId)).thenReturn(true);
        when(events.findCallMaxTeamSize(application.callId())).thenReturn(Optional.of(3));
        var service = new ResubmitProjectApplicationService(repository, users, events,
                Clock.fixed(now.plusSeconds(30), ZoneOffset.UTC), mock(com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort.class));

        assertThatThrownBy(() -> service.resubmit(new SubmitProjectApplicationCommand(application.id(), applicantId)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Corrige");
        verify(repository, never()).save(any());

        application.updateProposal("Propuesta corregida", "Problema", "Solucion", "Impacto", "LIMA", "SOFTWARE",
                List.copyOf(application.members()), applicantId, now.plusSeconds(20));
        var result = service.resubmit(new SubmitProjectApplicationCommand(application.id(), applicantId));

        assertThat(result.status()).isEqualTo("SUBMITTED");
        assertThat(result.reviews()).singleElement().satisfies(review ->
                assertThat(review.decision()).isEqualTo("OBSERVED"));
        verify(repository).save(application);
    }

    private ProjectApplication application(UUID applicantId, UUID reviewerId, Instant now) {
        ProjectApplication application = ProjectApplication.create("Propuesta", "Problema", "Solucion", "Impacto",
                ApplicationOriginType.OPEN_CALL, UUID.randomUUID(), UUID.randomUUID(), null, null,
                "LIMA", "SOFTWARE", applicantId, null,
                List.of(ApplicationMember.create(applicantId, now)), applicantId, now);
        application.addInitialProposalDocument("propuesta.pdf", "https://files/propuesta.pdf", "application/pdf",
                3, applicantId, now);
        var policy = new ApplicationLifecyclePolicy();
        application.sendOnCreate(applicantId, now, policy);
        application.observe(reviewerId, "Corrige el sustento", now.plusSeconds(10), policy);
        return application;
    }
}
