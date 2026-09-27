package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.query.GetMyApplicationHistoryQuery;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyApplicationHistoryUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class GetMyApplicationHistoryService implements GetMyApplicationHistoryUseCase {

    private final ProjectApplicationQueryPort applicationQuery;

    public GetMyApplicationHistoryService(ProjectApplicationQueryPort applicationQuery) {
        this.applicationQuery = applicationQuery;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<ProjectApplicationSummaryResult> get(GetMyApplicationHistoryQuery query) {
        String status = normalizeStatus(query.status());
        return applicationQuery.findHistoryByApplicantUserId(
                new GetMyApplicationHistoryQuery(query.applicantUserId(), status, query.page(), query.size()));
    }

    private String normalizeStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ApplicationStatus.valueOf(value.trim().toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException exception) {
            throw new BusinessException("APPLICATION_INVALID_STATUS", "El estado solicitado no es valido");
        }
    }
}
