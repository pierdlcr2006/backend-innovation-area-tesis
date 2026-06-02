package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class EventEditionNotFoundException extends BusinessException {

    public EventEditionNotFoundException(UUID editionId) {
        super("EVENT_EDITION_NOT_FOUND", "Event edition was not found: " + editionId);
    }
}
