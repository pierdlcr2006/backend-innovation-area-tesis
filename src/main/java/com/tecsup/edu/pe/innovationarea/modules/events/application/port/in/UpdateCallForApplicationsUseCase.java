package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;

public interface UpdateCallForApplicationsUseCase {

    CallForApplicationsResult update(UpdateCallForApplicationsCommand command);
}
