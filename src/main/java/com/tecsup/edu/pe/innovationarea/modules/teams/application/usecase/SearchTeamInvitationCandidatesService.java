package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamInvitationCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamInvitationCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SearchTeamInvitationCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamInvitationCandidateQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.teams.domain.exception.TeamNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchTeamInvitationCandidatesService implements SearchTeamInvitationCandidatesUseCase {

    private final TeamRepositoryPort teamRepository;
    private final TeamInvitationCandidateQueryPort candidateQueryPort;

    public SearchTeamInvitationCandidatesService(TeamRepositoryPort teamRepository, TeamInvitationCandidateQueryPort candidateQueryPort) {
        this.teamRepository = teamRepository;
        this.candidateQueryPort = candidateQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TeamInvitationCandidateResult> search(SearchTeamInvitationCandidatesQuery query) {
        var team = teamRepository.findById(query.teamId())
                .orElseThrow(() -> new TeamNotFoundException(query.teamId()));
        if (team.deleted()) {
            throw new TeamNotFoundException(query.teamId());
        }
        TeamUseCaseSupport.ensureManager(team, query.actorId());
        return candidateQueryPort.search(query);
    }
}
