package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamGroupingCandidatePort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.security.access.AccessDeniedException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SuggestTeamMembersServiceTest {

    @Test
    void ownerReceivesRankedCandidatesWithoutAutomaticMembership() {
        UUID owner = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(owner), Instant.parse("2026-10-17T10:00:00Z"));
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamGroupingCandidatePort candidates = mock(TeamGroupingCandidatePort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));
        var suggested = new TeamGroupingCandidatePort.GroupingCandidate(UUID.randomUUID(), "Ana Perez",
                "ana@tecsup.edu.pe", "LIMA", "SOFTWARE", "TI", null, 100);
        when(candidates.suggest(team.id().value(), owner, "LIMA", "SOFTWARE", "TI", 20))
                .thenReturn(List.of(suggested));

        var result = new SuggestTeamMembersService(teams, candidates)
                .suggest(team.id().value(), owner, "software", "ti", 20);

        assertThat(result).containsExactly(suggested);
        assertThat(team.members()).hasSize(1);
        verify(candidates).suggest(team.id().value(), owner, "LIMA", "SOFTWARE", "TI", 20);
    }

    @Test
    void preventsUnrelatedUserFromReadingSuggestions() {
        UUID owner = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(owner), Instant.parse("2026-10-17T10:00:00Z"));
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> new SuggestTeamMembersService(teams, mock(TeamGroupingCandidatePort.class))
                .suggest(team.id().value(), UUID.randomUUID(), null, null, 20))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void usesCurrentRequestingOwnerCareerWhenCreatorIsDifferent() {
        UUID creator = UUID.randomUUID();
        UUID currentOwner = UUID.randomUUID();
        Instant now = Instant.parse("2026-10-17T10:00:00Z");
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(creator), now);
        var invitation = team.inviteMember(new UserId(currentOwner), new UserId(creator), TeamRole.OWNER,
                null, now.plusSeconds(3600), now);
        team.acceptInvitation(invitation.id(), new UserId(currentOwner), now.plusSeconds(1));
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamGroupingCandidatePort candidates = mock(TeamGroupingCandidatePort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));

        new SuggestTeamMembersService(teams, candidates)
                .suggest(team.id().value(), currentOwner, null, null, 20);

        verify(candidates).suggest(team.id().value(), currentOwner, "LIMA", null, null, 20);
    }
}
