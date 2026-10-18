package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.ChangeTeamMemberRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ChangeTeamMemberRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamMembershipPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.service.TeamOwnershipPolicy;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ChangeTeamMemberRoleService implements ChangeTeamMemberRoleUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamEventPublisherPort eventPublisher;
    private final TeamOwnershipPolicy ownershipPolicy = new TeamOwnershipPolicy();
    private final TeamMembershipPolicy membershipPolicy = new TeamMembershipPolicy();
    private final Clock clock;

    public ChangeTeamMemberRoleService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult changeRole(ChangeTeamMemberRoleCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureOwner(team, command.actorId());
        var userId = new UserId(command.userId());
        TeamRole nextRole = TeamUseCaseSupport.parseRole(command.role(), TeamRole.MEMBER);
        membershipPolicy.ensureAssignableRole(nextRole);
        ownershipPolicy.ensureCanChangeRole(team, userId, nextRole);
        team.changeMemberRole(userId, nextRole, new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_MEMBER_ROLE_CHANGED");
        return TeamApplicationMapper.toResult(saved);
    }
}
