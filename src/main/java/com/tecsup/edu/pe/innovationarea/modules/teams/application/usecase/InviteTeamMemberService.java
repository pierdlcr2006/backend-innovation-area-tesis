package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.InviteTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.InviteTeamMemberUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationNotificationPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamInvitationPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamMembershipPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;

@Service
public class InviteTeamMemberService implements InviteTeamMemberUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamInvitationNotificationPort notificationPort;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamInvitationPolicy invitationPolicy = new TeamInvitationPolicy();
    private final TeamMembershipPolicy membershipPolicy = new TeamMembershipPolicy();
    private final Clock clock;

    public InviteTeamMemberService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamInvitationNotificationPort notificationPort, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.notificationPort = notificationPort;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult invite(InviteTeamMemberCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        TeamUseCaseSupport.ensureUserExists(command.invitedUserId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureManager(team, command.actorId());
        var now = clock.instant();
        var invitedUserId = new UserId(command.invitedUserId());
        invitationPolicy.ensureCanInvite(team, invitedUserId, now);
        TeamRole role = TeamUseCaseSupport.parseRole(command.role(), TeamRole.MEMBER);
        if (role == TeamRole.OWNER || role == TeamRole.CO_OWNER) {
            TeamUseCaseSupport.ensureOwner(team, command.actorId());
        }
        membershipPolicy.ensureAssignableRole(role);
        var invitation = team.inviteMember(invitedUserId, new UserId(command.actorId()), role, command.message(), now.plus(Duration.ofDays(Math.max(command.expiresInDays(), 1))), now);
        var saved = teamRepository.save(team);
        notificationPort.notifyInvitation(saved.id().value(), saved.name(), invitation.id().value(), command.invitedUserId());
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_MEMBER_INVITED");
        return TeamApplicationMapper.toResult(saved);
    }
}
