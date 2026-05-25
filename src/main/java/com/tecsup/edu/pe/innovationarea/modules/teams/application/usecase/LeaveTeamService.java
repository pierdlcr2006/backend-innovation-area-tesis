package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.LeaveTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.LeaveTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamOwnershipPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class LeaveTeamService implements LeaveTeamUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamOwnershipPolicy ownershipPolicy = new TeamOwnershipPolicy();
    private final Clock clock;

    public LeaveTeamService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult leave(LeaveTeamCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        var actorId = new UserId(command.actorId());
        ownershipPolicy.ensureCanLeave(team, actorId);
        team.leave(actorId, clock.instant());
        var saved = teamRepository.save(team);
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_MEMBER_LEFT");
        return TeamApplicationMapper.toResult(saved);
    }
}
