package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.command.DeleteTeamCommand;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.DeleteTeamUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamEventPublisherPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.UserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class DeleteTeamService implements DeleteTeamUseCase {

    private final TeamRepositoryPort teamRepository;
    private final UserLookupPort userLookup;
    private final TeamAuditPort teamAudit;
    private final TeamEventPublisherPort eventPublisher;
    private final Clock clock;

    public DeleteTeamService(TeamRepositoryPort teamRepository, UserLookupPort userLookup, TeamAuditPort teamAudit, TeamEventPublisherPort eventPublisher, Clock clock) {
        this.teamRepository = teamRepository;
        this.userLookup = userLookup;
        this.teamAudit = teamAudit;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void delete(DeleteTeamCommand command) {
        TeamUseCaseSupport.ensureUserExists(command.actorId(), userLookup);
        var team = teamRepository.findById(command.teamId()).orElseThrow(() -> new TeamNotFoundException(command.teamId()));
        team.markDeleted(new UserId(command.actorId()), clock.instant());
        teamRepository.save(team);
        teamAudit.recordTeamDeleted(command.teamId(), command.actorId());
        eventPublisher.publishTeamChanged(command.teamId(), "TEAM_DELETED");
    }
}
