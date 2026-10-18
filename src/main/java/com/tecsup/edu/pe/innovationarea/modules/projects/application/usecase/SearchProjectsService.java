package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.query.SearchProjectsQuery;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.ProjectSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.SearchProjectsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.ProjectRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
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
        if (query.page() < 0 || query.size() < 1 || query.size() > 100) {
            throw new BusinessException("PROJECT_SEARCH_PAGE_INVALID", "La página debe ser no negativa y el tamaño debe estar entre 1 y 100");
        }
        if (query.startFrom() != null && query.endTo() != null && query.startFrom().isAfter(query.endTo())) {
            throw new BusinessException("PROJECT_SEARCH_DATE_RANGE_INVALID", "La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        if (query.createdFrom() != null && query.createdTo() != null && query.createdFrom().isAfter(query.createdTo())) {
            throw new BusinessException("PROJECT_SEARCH_DATE_RANGE_INVALID", "El inicio de creación no puede ser posterior al fin");
        }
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
