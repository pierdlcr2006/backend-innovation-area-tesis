package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;

public interface UpdateEventEditionUseCase {

    EventEditionResult update(UpdateEventEditionCommand command);
}
