package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamParticipationResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamActivityUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ListTeamActivityService implements ListTeamActivityUseCase {

    private final TeamRepositoryPort teamRepository;

    public ListTeamActivityService(TeamRepositoryPort teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamParticipationResult> listActivity(UUID teamId) {
        var team = teamRepository.findById(teamId).orElseThrow(() -> new TeamNotFoundException(teamId));
        return team.participations().stream()
                .map(TeamApplicationMapper::toResult)
                .sorted(Comparator.comparing(TeamParticipationResult::occurredAt).reversed())
                .toList();
    }
}
