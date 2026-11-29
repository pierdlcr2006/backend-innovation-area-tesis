package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.ListMyProjectApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListMyProjectApplicationsService implements ListMyProjectApplicationsUseCase {

    private final ProjectApplicationQueryPort applicationQuery;

    public ListMyProjectApplicationsService(ProjectApplicationQueryPort applicationQuery) {
        this.applicationQuery = applicationQuery;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectApplicationSummaryResult> listByApplicant(UUID applicantUserId) {
        return applicationQuery.findByApplicantUserId(applicantUserId);
    }
}
