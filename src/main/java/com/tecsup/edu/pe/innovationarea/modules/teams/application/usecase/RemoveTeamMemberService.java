package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.RemoveTeamMemberCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.RemoveTeamMemberUseCase;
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
public class RemoveTeamMemberService implements RemoveTeamMemberUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamOwnershipPolicy ownershipPolicy = new TeamOwnershipPolicy();
    private final Clock clock;

    public RemoveTeamMemberService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult removeMember(RemoveTeamMemberCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureManager(team, command.actorId());
        var userId = new UserId(command.userId());
        ownershipPolicy.ensureCanRemoveMember(team, userId);
        team.removeMember(userId, new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_MEMBER_REMOVED");
        return TeamApplicationMapper.toResult(saved);
    }
}
