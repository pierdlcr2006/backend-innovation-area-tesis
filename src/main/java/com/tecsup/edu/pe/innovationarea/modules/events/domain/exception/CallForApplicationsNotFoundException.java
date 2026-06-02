package com.tecsup.edu.pe.innovationarea.modules.events.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class CallForApplicationsNotFoundException extends BusinessException {

    public CallForApplicationsNotFoundException(UUID callId) {
        super("EVENT_CALL_NOT_FOUND", "Call for applications was not found: " + callId);
    }
}
