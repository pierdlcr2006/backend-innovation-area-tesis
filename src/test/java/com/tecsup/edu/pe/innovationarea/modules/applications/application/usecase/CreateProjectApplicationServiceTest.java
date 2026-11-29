package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ApplicationMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.CreateProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationEventLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationRequirementsContext;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateProjectApplicationServiceTest {

    @Test
    void teacherRefersStudentsWithoutBecomingApplicantOrTeamMember() {
        UUID teacherId = UUID.randomUUID();
        UUID leaderId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        ApplicationDocumentStoragePort storage = mock(ApplicationDocumentStoragePort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(users.existsActiveById(teacherId)).thenReturn(true);
        when(users.existsActiveTeacherById(teacherId)).thenReturn(true);
        when(users.existsActiveById(leaderId)).thenReturn(true);
        when(users.existsActiveById(studentId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findRequirementsContext(editionId, null, null)).thenReturn(Optional.of(
                new ApplicationRequirementsContext("PITCH_COMPETITION", "Pitch Competition", editionId,
                        "Edicion 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 31),
                        null, null, null, null, null, null, null, 3,
                        null, null, null, null, null, null)));
        when(storage.store(any())).thenReturn(new ApplicationDocumentStorageResult("propuesta.pdf",
                "https://files/propuesta.pdf", "application/pdf", 4));
        when(applications.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service = new CreateProjectApplicationService(applications, storage, users, events,
                Clock.fixed(Instant.parse("2026-10-17T10:00:00Z"), ZoneOffset.UTC), mock(com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort.class));
        var command = new CreateProjectApplicationCommand("Propuesta", "Problema", "Solucion", "Impacto",
                "TEACHER_REFERRAL", editionId, null, null, null, "LIMA", "SOFTWARE", teacherId,
                List.of(new ApplicationMemberCommand(leaderId), new ApplicationMemberCommand(studentId)),
                "propuesta.pdf", "application/pdf", 4, new ByteArrayInputStream(new byte[]{1, 2, 3, 4}), teacherId, null);

        var result = service.create(command);

        assertThat(result.applicantUserId()).isEqualTo(leaderId);
        assertThat(result.teacherReferrerUserId()).isEqualTo(teacherId);
        assertThat(result.status()).isEqualTo("SUBMITTED");
        assertThat(result.members()).extracting(member -> member.userId()).containsExactly(leaderId, studentId);
    }

    @Test
    void validatesCallTeamLimitBeforeStoringTheProposal() {
        UUID actorId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID callId = UUID.randomUUID();
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        ApplicationDocumentStoragePort storage = mock(ApplicationDocumentStoragePort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(users.existsActiveById(memberId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findActiveOpenCallIdForEdition(editionId)).thenReturn(Optional.of(callId));
        when(events.existsOpenCallForEdition(callId, editionId)).thenReturn(true);
        when(events.findRequirementsContext(editionId, callId, null)).thenReturn(Optional.of(
                new ApplicationRequirementsContext("PITCH_COMPETITION", "Pitch Competition", editionId,
                        "Edicion 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 31),
                        callId, "Convocatoria", null, null, null, "Reglas", "Requisitos", 1,
                        null, null, null, null, null, null)));
        var service = new CreateProjectApplicationService(applications, storage, users, events,
                Clock.fixed(Instant.parse("2026-09-26T20:00:00Z"), ZoneOffset.UTC), mock(com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort.class));
        var command = new CreateProjectApplicationCommand("Propuesta", "Problema", "Solucion", "Impacto",
                "OPEN_CALL", editionId, null, null, null, "LIMA", "SOFTWARE", null,
                List.of(new ApplicationMemberCommand(memberId)), "propuesta.pdf", "application/pdf", 4,
                new ByteArrayInputStream(new byte[]{1, 2, 3, 4}), actorId, null);

        assertThatThrownBy(() -> service.create(command))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("APPLICATION_TEAM_SIZE_EXCEEDED");

        verify(storage, never()).store(any());
        verify(applications, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void linksTheSelectedTeamAndRejectsUnavailableOrOversizedTeams(int maxTeamSize) {
        UUID actorId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();
        UUID editionId = UUID.randomUUID();
        UUID callId = UUID.randomUUID();
        ProjectApplicationRepositoryPort applications = mock(ProjectApplicationRepositoryPort.class);
        ApplicationDocumentStoragePort storage = mock(ApplicationDocumentStoragePort.class);
        ApplicationUserLookupPort users = mock(ApplicationUserLookupPort.class);
        ApplicationEventLookupPort events = mock(ApplicationEventLookupPort.class);
        when(users.existsActiveById(actorId)).thenReturn(true);
        when(users.existsActiveById(memberId)).thenReturn(true);
        when(events.findOpenEditionEventType(editionId)).thenReturn(Optional.of("PITCH_COMPETITION"));
        when(events.findActiveOpenCallIdForEdition(editionId)).thenReturn(Optional.of(callId));
        when(events.existsOpenCallForEdition(callId, editionId)).thenReturn(true);
        when(events.findRequirementsContext(editionId, callId, null)).thenReturn(Optional.of(
                new ApplicationRequirementsContext("PITCH_COMPETITION", "Pitch Competition", editionId,
                        "Edicion 2026", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 31),
                        callId, "Convocatoria", null, null, null, "Reglas", "Requisitos", maxTeamSize,
                        null, null, null, null, null, null)));
        var service = new CreateProjectApplicationService(applications, storage, users, events,
                Clock.fixed(Instant.parse("2026-09-26T20:00:00Z"), ZoneOffset.UTC), mock(com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationStatusNotificationPort.class));
        var command = new CreateProjectApplicationCommand("Propuesta", "Problema", "Solucion", "Impacto",
                "OPEN_CALL", editionId, null, null, null, "LIMA", "SOFTWARE", null,
                List.of(), "propuesta.pdf", "application/pdf", 4,
                new ByteArrayInputStream(new byte[]{1, 2, 3, 4}), actorId, teamId);

        if (maxTeamSize == 0) {
            when(applications.lockAvailableTeamMembers(teamId, actorId)).thenReturn(Optional.empty());
        } else {
            when(applications.lockAvailableTeamMembers(teamId, actorId)).thenReturn(Optional.of(List.of(memberId)));
        }

        if (maxTeamSize < 2) {
            assertThatThrownBy(() -> service.create(command))
                    .isInstanceOf(BusinessException.class)
                    .extracting("code").isEqualTo(maxTeamSize == 0 ? "APPLICATION_TEAM_UNAVAILABLE" : "APPLICATION_TEAM_SIZE_EXCEEDED");
            verify(storage, never()).store(any());
            verify(applications, never()).save(any());
            return;
        }

        when(storage.store(any())).thenReturn(new ApplicationDocumentStorageResult("propuesta.pdf",
                "https://files/propuesta.pdf", "application/pdf", 4));
        when(applications.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var result = service.create(command);
        assertThat(result.members()).extracting(member -> member.userId()).containsExactly(actorId, memberId);
        verify(applications).linkTeam(result.id(), teamId, Instant.parse("2026-09-26T20:00:00Z"));
    }
}
