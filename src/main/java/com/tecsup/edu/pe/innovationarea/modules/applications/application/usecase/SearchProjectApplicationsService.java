package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.SearchProjectApplicationsQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.SearchProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationOriginType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class SearchProjectApplicationsService implements SearchProjectApplicationsUseCase {

    private final ProjectApplicationQueryPort applicationQuery;

    public SearchProjectApplicationsService(ProjectApplicationQueryPort applicationQuery) {
        this.applicationQuery = applicationQuery;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectApplicationSummaryResult> search(SearchProjectApplicationsQuery query) {
        if (query.page() < 0 || query.size() < 1 || query.size() > 100) {
            throw new BusinessException("APPLICATION_INVALID_PAGINATION", "La pagina debe ser positiva y el tamano estar entre 1 y 100");
        }
        if (query.q() != null && query.q().length() > 180) {
            throw new BusinessException("APPLICATION_SEARCH_TOO_LONG", "El texto de busqueda no puede superar 180 caracteres");
        }
        String status = normalizeStatus(query.status());
        String origin = normalizeOrigin(query.originType());
        return applicationQuery.search(new SearchProjectApplicationsQuery(query.q(), status, origin,
                query.eventEditionId(), query.callId(), query.challengeId(), query.campusCode(),
                query.innovationLineCode(), query.page(), query.size()));
    }

    private String normalizeStatus(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return ApplicationStatus.valueOf(value.trim().toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_STATUS", "El estado de postulacion no es valido");
        }
    }

    private String normalizeOrigin(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return ApplicationOriginType.valueOf(value.trim().toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_ORIGIN_TYPE", "La modalidad de postulacion no es valida");
        }
    }
}
