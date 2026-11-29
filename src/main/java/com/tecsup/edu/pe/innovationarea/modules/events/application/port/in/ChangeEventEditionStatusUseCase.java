package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeEventEditionStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;

public interface ChangeEventEditionStatusUseCase {

    EventEditionResult change(ChangeEventEditionStatusCommand command);
}
