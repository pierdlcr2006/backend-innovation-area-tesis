package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SuggestTeamMembersUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamGroupingCandidatePort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamGroupingCandidatePort.GroupingCandidate;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamRole;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SuggestTeamMembersService implements SuggestTeamMembersUseCase {

    private final TeamRepositoryPort teams;
    private final TeamGroupingCandidatePort candidates;

    public SuggestTeamMembersService(TeamRepositoryPort teams, TeamGroupingCandidatePort candidates) {
        this.teams = teams;
        this.candidates = candidates;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupingCandidate> suggest(UUID teamId, UUID actorId, String careerCode, String areaCode, int limit) {
        if (limit < 1 || limit > 50) {
            throw new BusinessException("TEAM_GROUPING_INVALID_LIMIT", "El limite debe estar entre 1 y 50");
        }
        var team = teams.findById(teamId).orElseThrow(() -> new TeamNotFoundException(teamId));
        if (team.deleted() || !team.hasActiveMember(new UserId(actorId), TeamRole.OWNER)) {
            throw new AccessDeniedException("Solo un propietario de equipo activo puede buscar candidatos");
        }
        return candidates.suggest(teamId, team.createdBy().value(), team.campusCode().value(),
                trimToNull(careerCode), trimToNull(areaCode), limit);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
