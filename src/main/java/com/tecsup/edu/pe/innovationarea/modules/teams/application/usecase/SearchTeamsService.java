package com.tecsup.edu.pe.innovationarea.modules.teams.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.query.SearchTeamsQuery;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.dto.result.TeamSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.mapper.TeamApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.in.SearchTeamsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out.TeamRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchTeamsService implements SearchTeamsUseCase {

    private final TeamRepositoryPort teamRepository;

    public SearchTeamsService(TeamRepositoryPort teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<TeamSummaryResult> search(SearchTeamsQuery query) {
        if (query.status() != null && !query.status().isBlank()) {
            TeamUseCaseSupport.parseStatus(query.status());
        }
        var result = teamRepository.search(query);
        return new PagedResult<>(
                result.content().stream().map(TeamApplicationMapper::toSummary).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }
}
