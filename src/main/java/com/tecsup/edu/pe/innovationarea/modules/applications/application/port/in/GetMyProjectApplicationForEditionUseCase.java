package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;

import java.util.Optional;
import java.util.UUID;

public interface GetMyProjectApplicationForEditionUseCase {

    Optional<ProjectApplicationSummaryResult> get(UUID applicantUserId, UUID eventEditionId);
}
