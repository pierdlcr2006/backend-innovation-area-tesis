package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RespondTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.RejectTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamInvitationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class RejectTeamInvitationService implements RejectTeamInvitationUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final Clock clock;

    public RejectTeamInvitationService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult reject(RespondTeamInvitationCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findByInvitationId(command.invitationId()).orElseThrow(() -> new TeamInvitationNotFoundException(command.invitationId()));
        var invitation = team.invitations().stream()
                .filter(candidate -> candidate.id().value().equals(command.invitationId()))
                .filter(candidate -> candidate.invitedUserId().value().equals(command.actorId()))
                .findFirst()
                .orElseThrow(() -> new BusinessException("TEAM_INVITATION_FORBIDDEN", "Only the invited user can reject this invitation"));
        team.rejectInvitation(new InvitationId(command.invitationId()), new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_INVITATION_REJECTED");
        var inviter = invitation.invitedBy().value();
        if (!inviter.equals(command.actorId())) {
            eventPublisher.invitationResponded(saved.id().value(), inviter, saved.name(), false);
        }
        return TeamApplicationMapper.toResult(saved);
    }
}
