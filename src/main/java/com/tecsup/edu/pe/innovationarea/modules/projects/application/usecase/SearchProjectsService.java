package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchProjectsService implements SearchProjectsUseCase {

    private final ProjectRepositoryPort projectRepository;

    public SearchProjectsService(ProjectRepositoryPort projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectSummaryResult> search(SearchProjectsQuery query) {
        if (query.status() != null && !query.status().isBlank()) {
            ProjectUseCaseSupport.parseStatus(query.status());
        }
        var result = projectRepository.search(query);
        return new PagedResult<>(
                result.content().stream().map(ProjectApplicationMapper::toSummary).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }
}
