package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;

import java.util.List;

public interface ListInnovationEventsUseCase {

    List<InnovationEventResult> list();
}
