package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

public interface ResubmitProjectApplicationUseCase {

    ProjectApplicationResult resubmit(SubmitProjectApplicationCommand command);
}
