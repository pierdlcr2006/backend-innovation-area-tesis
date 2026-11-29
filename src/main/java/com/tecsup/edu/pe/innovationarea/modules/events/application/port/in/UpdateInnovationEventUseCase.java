package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;

public interface UpdateInnovationEventUseCase {

    InnovationEventResult update(UpdateInnovationEventCommand command);
}
