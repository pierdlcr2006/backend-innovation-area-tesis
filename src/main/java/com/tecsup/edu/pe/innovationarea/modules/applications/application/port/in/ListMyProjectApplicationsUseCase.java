package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationSummaryResult;

import java.util.List;
import java.util.UUID;

public interface ListMyProjectApplicationsUseCase {

    List<ProjectApplicationSummaryResult> listByApplicant(UUID applicantUserId);
}
