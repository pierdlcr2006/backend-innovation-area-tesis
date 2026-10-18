package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CreateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.InviteTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.GetTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.InviteTeamMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLinkPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamApplicationLookupPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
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

class CreateTeamFromApplicationServiceTest {

    private final TeamApplicationLookupPort lookup = mock(TeamApplicationLookupPort.class);
    private final TeamApplicationLinkPort link = mock(TeamApplicationLinkPort.class);
    private final CreateTeamUseCase createTeam = mock(CreateTeamUseCase.class);
    private final InviteTeamMemberUseCase inviteMember = mock(InviteTeamMemberUseCase.class);
    private final GetTeamUseCase getTeam = mock(GetTeamUseCase.class);
    private final Instant now = Instant.parse("2026-10-17T10:00:00Z");
    private final CreateTeamFromApplicationService service = new CreateTeamFromApplicationService(
            lookup, link, createTeam, inviteMember, getTeam, Clock.fixed(now, ZoneOffset.UTC));

    @Test
    void createsOneLinkedTeamAndInvitesOtherApplicants() {
        UUID applicationId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        var team = team(teamId, ownerId);
        when(lookup.findByIdForUpdate(applicationId)).thenReturn(Optional.of(snapshot(applicationId, ownerId,
                "SUBMITTED", List.of(ownerId, otherId))));
        when(link.findTeamId(applicationId)).thenReturn(Optional.empty());
        when(createTeam.create(any(CreateTeamCommand.class))).thenReturn(team);
        when(inviteMember.invite(any(InviteTeamMemberCommand.class))).thenReturn(team);

        var result = service.create(applicationId, ownerId);

        assertThat(result.applicationId()).isEqualTo(applicationId);
        assertThat(result.team()).isSameAs(team);
        verify(createTeam).create(new CreateTeamCommand("Propuesta", "Equipo de la postulacion " + applicationId,
                "LIMA", java.util.Set.of(), ownerId));
        verify(inviteMember).invite(new InviteTeamMemberCommand(teamId, otherId, "MEMBER",
                "Te invitamos al equipo de la postulacion Propuesta", 14, ownerId));
        verify(link).link(applicationId, teamId, now);
    }

    @Test
    void retryReturnsExistingTeamWithoutReinviting() {
        UUID applicationId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID teamId = UUID.randomUUID();
        var team = team(teamId, ownerId);
        when(lookup.findByIdForUpdate(applicationId)).thenReturn(Optional.of(snapshot(applicationId, ownerId,
                "OBSERVED", List.of(ownerId))));
        when(link.findTeamId(applicationId)).thenReturn(Optional.of(teamId));
        when(getTeam.getById(teamId)).thenReturn(team);

        assertThat(service.create(applicationId, ownerId).team()).isSameAs(team);
        verify(createTeam, never()).create(any());
        verify(inviteMember, never()).invite(any());
    }

    @Test
    void rejectsUnrelatedActorAndDraft() {
        UUID applicationId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        when(lookup.findByIdForUpdate(applicationId)).thenReturn(Optional.of(snapshot(applicationId, ownerId,
                "DRAFT", List.of(ownerId))));
        assertThatThrownBy(() -> service.create(applicationId, UUID.randomUUID()))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.create(applicationId, ownerId))
                .isInstanceOf(BusinessException.class);
        verify(createTeam, never()).create(any());
    }

    private TeamApplicationLookupPort.ApplicationSnapshot snapshot(UUID id, UUID applicant, String status,
                                                                   List<UUID> members) {
        return new TeamApplicationLookupPort.ApplicationSnapshot(id, "Propuesta", status, "LIMA", applicant, members);
    }

    private TeamResult team(UUID id, UUID ownerId) {
        return new TeamResult(id, "Propuesta", null, "LIMA", "ACTIVE", false, 1, java.util.Set.of(),
                ownerId, ownerId, now, now, List.of(), List.of(), List.of(), List.of());
    }
}
