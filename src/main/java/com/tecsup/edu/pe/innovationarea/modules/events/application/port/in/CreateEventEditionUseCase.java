package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;

public interface CreateEventEditionUseCase {

    EventEditionResult create(CreateEventEditionCommand command);
}
