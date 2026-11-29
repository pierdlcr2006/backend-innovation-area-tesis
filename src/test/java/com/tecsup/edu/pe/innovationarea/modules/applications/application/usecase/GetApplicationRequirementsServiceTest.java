package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationRequirementsContext;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetApplicationRequirementsServiceTest {

    @Test
    void returnsEnrichedOpenCallRequirementsAndDocumentRules() {
        UUID actorId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID callId = UUID.randomUUID();
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findActiveOpenCallIdForEdition(editionId)).thenReturn(Optional.of(callId));
        when(events.existsOpenCallForEdition(callId, editionId)).thenReturn(true);
        when(events.findRequirementsContext(editionId, callId, null)).thenReturn(Optional.of(context(editionId, callId)));
        when(applications.existsByApplicantUserIdAndEventEditionIdAndStatuses(
                org.mockito.ArgumentMatchers.eq(actorId), org.mockito.ArgumentMatchers.eq(editionId), anySet()))
                .thenReturn(false);

        var result = new GetApplicationRequirementsService(events, users, applications)
                .get(editionId, "open_call", null, null, actorId);

        assertThat(result.eligible()).isTrue();
        assertThat(result.eventName()).isEqualTo("Pitch Competition");
        assertThat(result.callDescription()).isEqualTo("Descripción publicada");
        assertThat(result.callId()).isEqualTo(callId);
        assertThat(result.callStartDate()).isEqualTo(LocalDate.of(2026, 10, 1));
        assertThat(result.callEndDate()).isEqualTo(LocalDate.of(2026, 10, 15));

        assertThat(result.callRequirements()).isEqualTo("Ser estudiante activo");
        assertThat(result.maxTeamSize()).isEqualTo(4);
        assertThat(result.documentRequirements()).hasSize(3);
        assertThat(result.documentRequirements()).filteredOn(rule -> rule.documentType().equals("PROPOSAL"))
                .singleElement().satisfies(rule -> assertThat(rule.allowedExtensions()).contains("pdf", "docx"));
    }

    @Test
    void reportsExistingActiveApplicationAsBlockingReason() {
        UUID actorId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID callId = UUID.randomUUID();
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findActiveOpenCallIdForEdition(editionId)).thenReturn(Optional.of(callId));
        when(events.existsOpenCallForEdition(callId, editionId)).thenReturn(true);
        when(events.findRequirementsContext(editionId, callId, null)).thenReturn(Optional.of(context(editionId, callId)));
        when(applications.existsByApplicantUserIdAndEventEditionIdAndStatuses(
                org.mockito.ArgumentMatchers.eq(actorId), org.mockito.ArgumentMatchers.eq(editionId), anySet()))
                .thenReturn(true);

        var result = new GetApplicationRequirementsService(events, users, applications)
                .get(editionId, "OPEN_CALL", null, null, actorId);

        assertThat(result.eligible()).isFalse();
        assertThat(result.blockingReasons()).containsExactly(
                "Ya existe una postulacion activa del participante para esta edicion");
    }

    @Test
    void reportsAnOpenEditionWithoutAnActiveCallAsIneligible() {
        UUID actorId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findRequirementsContext(editionId, null, null)).thenReturn(Optional.of(context(editionId, null)));

        var result = new GetApplicationRequirementsService(events, users, applications)
                .get(editionId, "OPEN_CALL", null, null, actorId);

        assertThat(result.eligible()).isFalse();
        assertThat(result.callId()).isNull();
        assertThat(result.blockingReasons()).containsExactly("Esta edición aún no tiene una convocatoria abierta.");
    }

    private ApplicationRequirementsContext context(UUID editionId, UUID callId) {
        return new ApplicationRequirementsContext("PITCH_COMPETITION", "Pitch Competition", editionId,
                "Pitch Competition 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 31),
                callId, "Convocatoria 2026", "Descripción publicada", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), "Reglas publicadas", "Ser estudiante activo", 4,
                null, null, null, null, null, null);
    }
}
