package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamMemberDetailsResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamMemberQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListTeamMembersService implements ListTeamMembersUseCase {

    private final TeamRepositoryPort teamRepository;
    private final TeamMemberQueryPort memberQueryPort;

    public ListTeamMembersService(TeamRepositoryPort teamRepository, TeamMemberQueryPort memberQueryPort) {
        this.teamRepository = teamRepository;
        this.memberQueryPort = memberQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamMemberDetailsResult> list(UUID teamId) {
        var team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        if (team.deleted()) {
            throw new TeamNotFoundException(teamId);
        }
        return memberQueryPort.listByTeamId(teamId);
    }
}
