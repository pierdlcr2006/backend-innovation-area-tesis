package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamActivityUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActivityQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListTeamActivityService implements ListTeamActivityUseCase {

    private final TeamRepositoryPort teamRepository;
    private final TeamActivityQueryPort activityQueryPort;

    public ListTeamActivityService(TeamRepositoryPort teamRepository, TeamActivityQueryPort activityQueryPort) {
        this.teamRepository = teamRepository;
        this.activityQueryPort = activityQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamActivityResult> listActivity(UUID teamId) {
        var team = teamRepository.findById(teamId).orElseThrow(() -> new TeamNotFoundException(teamId));
        if (team.deleted()) {
            throw new TeamNotFoundException(teamId);
        }
        return activityQueryPort.listByTeamId(teamId);
    }
}
