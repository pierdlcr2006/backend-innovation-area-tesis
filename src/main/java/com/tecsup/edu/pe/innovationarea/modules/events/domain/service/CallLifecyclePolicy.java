package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.LocalDate;

public final class CallLifecyclePolicy {

    private CallLifecyclePolicy() {
    }

    public static void validateCreation(CallForApplications call, EventEdition edition, LocalDate today) {
        validateDatesWithinEdition(call, edition);
        validateOpenRules(call.status(), call.endDate(), edition, today);
    }

    public static void validateTransition(CallForApplications call, EventEdition edition, CallStatus next, LocalDate today) {
        if (!isAllowed(call.status(), next)) {
            throw new BusinessException("EVENT_INVALID_STATUS_TRANSITION", "Call cannot move from " + call.status() + " to " + next);
        }
        validateOpenRules(next, call.endDate(), edition, today);
    }

    private static boolean isAllowed(CallStatus current, CallStatus next) {
        return switch (current) {
            case DRAFT -> next == CallStatus.OPEN;
            case OPEN -> next == CallStatus.CLOSED;
            case CLOSED -> next == CallStatus.ARCHIVED;
            case ARCHIVED -> false;
        };
    }

    private static void validateDatesWithinEdition(CallForApplications call, EventEdition edition) {
        if (call.startDate().isBefore(edition.startDate()) || call.endDate().isAfter(edition.endDate())) {
            throw new BusinessException("EVENT_CALL_DATES_OUT_OF_EDITION", "Call dates must be within the event edition date range");
        }
    }

    private static void validateOpenRules(CallStatus status, LocalDate endDate, EventEdition edition, LocalDate today) {
        if (status != CallStatus.OPEN) {
            return;
        }
        if (edition.status() != EventEditionStatus.OPEN) {
            throw new BusinessException("EVENT_CALL_OPEN_NOT_ALLOWED", "A call can only be opened when its event edition is OPEN");
        }
        if (endDate.isBefore(today)) {
            throw new BusinessException("EVENT_CALL_EXPIRED", "A call cannot be opened after its end date");
        }
    }
}
