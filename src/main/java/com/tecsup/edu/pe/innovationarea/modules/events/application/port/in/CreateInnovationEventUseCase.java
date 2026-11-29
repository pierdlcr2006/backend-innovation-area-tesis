package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;

public interface CreateInnovationEventUseCase {

    InnovationEventResult create(CreateInnovationEventCommand command);
}
