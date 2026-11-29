package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.GetMyProjectApplicationForEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationQueryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class GetMyProjectApplicationForEditionService implements GetMyProjectApplicationForEditionUseCase {

    private final ProjectApplicationQueryPort applicationQuery;

    public GetMyProjectApplicationForEditionService(ProjectApplicationQueryPort applicationQuery) {
        this.applicationQuery = applicationQuery;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectApplicationSummaryResult> get(UUID applicantUserId, UUID eventEditionId) {
        return applicationQuery.findByApplicantUserIdAndEventEditionId(applicantUserId, eventEditionId);
    }
}
