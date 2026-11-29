package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeCallStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;

public interface ChangeCallStatusUseCase {

    CallForApplicationsResult change(ChangeCallStatusCommand command);
}
