package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RespondTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorshipPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamInvitationStatus;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.ProjectId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AcceptTeamInvitationServiceTest {
    private static final Instant NOW = Instant.parse("2026-10-21T12:00:00Z");

    @Test
    void acceptingMentorInvitationAlsoAssignsLinkedProject() {
        UUID owner = UUID.randomUUID();
        UUID teacher = UUID.randomUUID();
        UUID project = UUID.randomUUID();
        Team team = team(owner);
        team.linkProject(new ProjectId(project), new UserId(owner), NOW);
        var invitation = team.inviteMember(new UserId(teacher), new UserId(owner), TeamRole.MENTOR,
                null, NOW.plusSeconds(3600), NOW);
        TeamRepositoryPort repository = mock(TeamRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        TeamEventPublisherPort events = mock(TeamEventPublisherPort.class);
        TeamProjectMentorshipPort mentorship = mock(TeamProjectMentorshipPort.class);
        when(users.existsActiveById(teacher)).thenReturn(true);
        when(repository.findByInvitationId(invitation.id().value())).thenReturn(Optional.of(team));
        when(repository.save(team)).thenReturn(team);

        service(repository, users, events, mentorship).accept(new RespondTeamInvitationCommand(invitation.id().value(), teacher));

        assertThat(team.invitations().getFirst().status()).isEqualTo(TeamInvitationStatus.ACCEPTED);
        assertThat(team.hasActiveMember(new UserId(teacher), TeamRole.MENTOR)).isTrue();
        verify(mentorship).acceptMentor(project, teacher);
    }

    @Test
    void mentorInvitationWithoutUniqueLinkedProjectIsNotAccepted() {
        UUID owner = UUID.randomUUID();
        UUID teacher = UUID.randomUUID();
        Team team = team(owner);
        var invitation = team.inviteMember(new UserId(teacher), new UserId(owner), TeamRole.MENTOR,
                null, NOW.plusSeconds(3600), NOW);
        TeamRepositoryPort repository = mock(TeamRepositoryPort.class);
        UserLookupPort users = mock(UserLookupPort.class);
        TeamProjectMentorshipPort mentorship = mock(TeamProjectMentorshipPort.class);
        when(users.existsActiveById(teacher)).thenReturn(true);
        when(repository.findByInvitationId(invitation.id().value())).thenReturn(Optional.of(team));

        assertThatThrownBy(() -> service(repository, users, mock(TeamEventPublisherPort.class), mentorship)
                .accept(new RespondTeamInvitationCommand(invitation.id().value(), teacher)))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("TEAM_MENTOR_PROJECT_REQUIRED");
        assertThat(team.invitations().getFirst().status()).isEqualTo(TeamInvitationStatus.PENDING);
        verify(repository, never()).save(any());
        verify(mentorship, never()).acceptMentor(any(), any());
    }

    private static Team team(UUID owner) {
        return Team.create(TeamId.newId(), "Equipo", null, new CampusCode("LIMA"), Set.of(), new UserId(owner), NOW);
    }

    private static AcceptTeamInvitationService service(TeamRepositoryPort repository, UserLookupPort users,
                                                       TeamEventPublisherPort events, TeamProjectMentorshipPort mentorship) {
        return new AcceptTeamInvitationService(repository, users, events, mentorship,
                Clock.fixed(NOW.plusSeconds(1), ZoneOffset.UTC));
    }
}
