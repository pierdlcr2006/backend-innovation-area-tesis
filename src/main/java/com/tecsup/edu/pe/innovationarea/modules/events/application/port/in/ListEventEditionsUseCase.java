package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;

import java.util.List;
import java.util.UUID;

public interface ListEventEditionsUseCase {

    List<EventEditionResult> listByEvent(UUID eventId);
}
