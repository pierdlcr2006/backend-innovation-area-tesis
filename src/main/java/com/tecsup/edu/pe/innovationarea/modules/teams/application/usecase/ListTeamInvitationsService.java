package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamInvitationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListTeamInvitationsService implements ListTeamInvitationsUseCase {

    private final TeamRepositoryPort teamRepository;
    private final TeamInvitationQueryPort invitationQueryPort;

    public ListTeamInvitationsService(TeamRepositoryPort teamRepository, TeamInvitationQueryPort invitationQueryPort) {
        this.teamRepository = teamRepository;
        this.invitationQueryPort = invitationQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamInvitationDetailsResult> list(UUID teamId, UUID actorId) {
        var team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        if (team.deleted()) {
            throw new TeamNotFoundException(teamId);
        }
        TeamUseCaseSupport.ensureManager(team, actorId);
        return invitationQueryPort.listByTeamId(teamId);
    }
}
