package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.CreateTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.CreateTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.TeamId;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateTeamService implements CreateTeamUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final CampusLookupPort campusLookup;
    private final TeamAuditPort teamAudit;
    private final TeamEventPublisherPort eventPublisher;
    private final Clock clock;

    public CreateTeamService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, CampusLookupPort campusLookup, TeamAuditPort teamAudit, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.campusLookup = campusLookup;
        this.teamAudit = teamAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TeamResult create(CreateTeamCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        TeamUseCaseSupport.ensureCampusExists(command.campusCode(), campusLookup);
        var now = clock.instant();
        Team team = Team.create(TeamId.newId(), command.name(), command.description(), new CampusCode(command.campusCode()), command.tags(), new UserId(command.actorId()), now);
        Team saved = teamRepository.save(team);
        teamAudit.recordTeamCreated(saved.id().value(), command.actorId());
        eventPublisher.publishTeamChanged(saved.id().value(), "TEAM_CREATED");
        return TeamApplicationMapper.toResult(saved);
    }
}
