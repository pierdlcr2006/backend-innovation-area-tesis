package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchProjectApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchProjectApplicationsService implements SearchProjectApplicationsUseCase {

    private final ProjectApplicationQueryPort applicationQuery;

    public SearchProjectApplicationsService(ProjectApplicationQueryPort applicationQuery) {
        this.applicationQuery = applicationQuery;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectApplicationSummaryResult> search(SearchProjectApplicationsQuery query) {
        return applicationQuery.search(query);
    }
}
