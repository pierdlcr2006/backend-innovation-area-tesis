package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.ReviewProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

public interface ReviewProjectApplicationUseCase {

    ProjectApplicationResult review(ReviewProjectApplicationCommand command);
}
