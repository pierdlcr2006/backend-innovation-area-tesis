package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamActivityResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.ListTeamActivityUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamActivityQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamProjectMentorLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.Team;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.model.TeamParticipationType;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListTeamActivityService implements ListTeamActivityUseCase {

    private final TeamRepositoryPort teamRepository;
    private final TeamActivityQueryPort activityQueryPort;
    private final TeamProjectMentorLookupPort mentors;

    public ListTeamActivityService(TeamRepositoryPort teamRepository, TeamActivityQueryPort activityQueryPort,
                                   TeamProjectMentorLookupPort mentors) {
        this.teamRepository = teamRepository;
        this.activityQueryPort = activityQueryPort;
        this.mentors = mentors;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamActivityResult> listActivity(UUID teamId, UUID actorId, boolean canReadAll) {
        var team = teamRepository.findById(teamId).orElseThrow(() -> new TeamNotFoundException(teamId));
        ensureVisible(team, actorId, canReadAll);
        return activityQueryPort.listByTeamId(teamId);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TeamActivityResult> search(UUID teamId, UUID actorId, boolean canReadAll,
                                                  UUID memberId, String type, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("TEAM_ACTIVITY_INVALID_PAGINATION", "Pagina o tamano de pagina no valido");
        }
        var team = teamRepository.findById(teamId).orElseThrow(() -> new TeamNotFoundException(teamId));
        ensureVisible(team, actorId, canReadAll);
        String normalizedType = null;
        if (type != null && !type.isBlank()) {
            try {
                normalizedType = TeamParticipationType.valueOf(type.trim().toUpperCase(java.util.Locale.ROOT)).name();
            } catch (IllegalArgumentException exception) {
                throw new BusinessException("TEAM_ACTIVITY_INVALID_TYPE", "El tipo de actividad no es valido");
            }
        }
        return activityQueryPort.search(teamId, memberId, normalizedType, page, size);
    }

    private void ensureVisible(Team team,
                               UUID actorId, boolean canReadAll) {
        UserId viewerId = new UserId(actorId);
        boolean linkedMentor = !team.deleted() && team.projects().stream().anyMatch(project -> project.active()
                && mentors.isActiveMentor(project.projectId().value(), actorId));
        if (!canReadAll && !linkedMentor
                && team.members().stream().noneMatch(member -> member.userId().equals(viewerId))) {
            throw new AccessDeniedException("El historial del equipo solo es visible para sus integrantes");
        }
    }
}
