package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class InnovationEventNotFoundException extends BusinessException {

    public InnovationEventNotFoundException(UUID eventId) {
        super("EVENT_NOT_FOUND", "Innovation event was not found: " + eventId);
    }
}
