package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CancelTeamInvitationCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CancelTeamInvitationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.InvitationId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CancelTeamInvitationService implements CancelTeamInvitationUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final Clock clock;

    public CancelTeamInvitationService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult cancel(CancelTeamInvitationCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureManager(team, command.actorId());
        team.cancelInvitation(new InvitationId(command.invitationId()), new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_INVITATION_CANCELLED");
        return TeamApplicationMapper.toResult(saved);
    }
}
