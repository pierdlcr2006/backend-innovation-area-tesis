package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

public final class EventEditionLifecyclePolicy {

    private EventEditionLifecyclePolicy() {
    }

    public static void validateTransition(EventEditionStatus current, EventEditionStatus next) {
        if (!isAllowed(current, next)) {
            throw new BusinessException("EVENT_INVALID_STATUS_TRANSITION", "Event edition cannot move from " + current + " to " + next);
        }
    }

    private static boolean isAllowed(EventEditionStatus current, EventEditionStatus next) {
        return switch (current) {
            case DRAFT -> next == EventEditionStatus.OPEN;
            case OPEN -> next == EventEditionStatus.CLOSED;
            case CLOSED -> next == EventEditionStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
    }
}
