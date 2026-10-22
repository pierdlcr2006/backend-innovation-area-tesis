package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActivityQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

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

class ListTeamActivityServiceTest {

    @Test
    void activeProjectMentorCanReadLinkedTeamActivityWithoutBeingTeamMember() {
        UUID ownerId = UUID.randomUUID();
        UUID mentorId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(ownerId), Instant.parse("2026-10-17T10:00:00Z"));
        team.linkProject(new ProjectId(projectId), new UserId(ownerId), Instant.parse("2026-10-17T11:00:00Z"));
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamActivityQueryPort query = mock(TeamActivityQueryPort.class);
        TeamProjectMentorLookupPort mentors = mock(TeamProjectMentorLookupPort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));
        when(mentors.isActiveMentor(projectId, mentorId)).thenReturn(true);
        when(query.listByTeamId(team.id().value())).thenReturn(List.of());
        var service = new ListTeamActivityService(teams, query, mentors);

        assertThat(service.listActivity(team.id().value(), mentorId, false)).isEmpty();
        assertThatThrownBy(() -> service.listActivity(team.id().value(), UUID.randomUUID(), false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void delegatesFilteredMemberHistoryWithValidatedPagination() {
        UUID ownerId = UUID.randomUUID();
        Team team = Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(),
                new UserId(ownerId), Instant.parse("2026-10-17T10:00:00Z"));
        UUID memberId = UUID.randomUUID();
        TeamRepositoryPort teams = mock(TeamRepositoryPort.class);
        TeamActivityQueryPort query = mock(TeamActivityQueryPort.class);
        when(teams.findById(team.id().value())).thenReturn(Optional.of(team));
        var expected = new PagedResult<com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult>(
                List.of(), 0, 20, 0, 0, true, true);
        when(query.search(team.id().value(), memberId, "MEMBER_INVITED", 0, 20)).thenReturn(expected);
        var service = new ListTeamActivityService(teams, query, mock(TeamProjectMentorLookupPort.class));

        assertThat(service.search(team.id().value(), ownerId, false, memberId, "member_invited", 0, 20))
                .isSameAs(expected);
        verify(query).search(team.id().value(), memberId, "MEMBER_INVITED", 0, 20);
        assertThatThrownBy(() -> service.search(team.id().value(), ownerId, false, memberId, null, -1, 20))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.search(team.id().value(), ownerId, false, memberId, "INVALID", 0, 20))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.search(team.id().value(), UUID.randomUUID(), false,
                memberId, null, 0, 20)).isInstanceOf(AccessDeniedException.class);
    }
}
