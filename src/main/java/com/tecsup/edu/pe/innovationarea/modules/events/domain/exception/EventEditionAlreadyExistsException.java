package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public class EventEditionAlreadyExistsException extends BusinessException {

    public EventEditionAlreadyExistsException(int year, EventPeriod period) {
        super("EVENT_EDITION_ALREADY_EXISTS", "Event edition already exists for " + year + " " + period);
    }
}
