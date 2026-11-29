package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectTeamCandidatesQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectTeamCandidateResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectTeamCandidatesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectTeamCandidateQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.ProjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchProjectTeamCandidatesService implements SearchProjectTeamCandidatesUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final ProjectTeamCandidateQueryPort teamCandidateQueryPort;

    public SearchProjectTeamCandidatesService(ProjectRepositoryPort projectRepository, ProjectTeamCandidateQueryPort teamCandidateQueryPort) {
        this.projectRepository = projectRepository;
        this.teamCandidateQueryPort = teamCandidateQueryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectTeamCandidateResult> search(SearchProjectTeamCandidatesQuery query) {
        var project = projectRepository.findById(query.projectId())
                .orElseThrow(() -> new ProjectNotFoundException(query.projectId()));
        if (project.deleted()) {
            throw new ProjectNotFoundException(query.projectId());
        }
        return teamCandidateQueryPort.search(query);
    }
}
