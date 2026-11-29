package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.UpdateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.UpdateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateTeamService implements UpdateTeamUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final CampusLookupPort campusLookup;
    private final TeamAuditPort teamAudit;
    private final TeamEventPublisherPort eventPublisher;
    private final Clock clock;

    public UpdateTeamService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, CampusLookupPort campusLookup, TeamAuditPort teamAudit, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.campusLookup = campusLookup;
        this.teamAudit = teamAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult update(UpdateTeamCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        TeamUseCaseSupport.ensureCampusExists(command.campusCode(), campusLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        TeamUseCaseSupport.ensureManager(team, command.actorId());
        team.updateDetails(command.name(), command.description(), new CampusCode(command.campusCode()), command.tags(), new UserId(command.actorId()), clock.instant());
        var saved = teamRepository.save(team);
        teamAudit.recordTeamUpdated(saved.id().value(), command.actorId());
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_UPDATED");
        return TeamApplicationMapper.toResult(saved);
    }
}
