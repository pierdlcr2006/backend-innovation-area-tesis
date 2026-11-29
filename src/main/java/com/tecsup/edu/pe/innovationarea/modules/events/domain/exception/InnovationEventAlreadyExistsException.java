package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class InnovationEventAlreadyExistsException extends BusinessException {

    public InnovationEventAlreadyExistsException(InnovationEventType type) {
        super("EVENT_ALREADY_EXISTS", "Innovation event already exists for type: " + type);
    }
}
