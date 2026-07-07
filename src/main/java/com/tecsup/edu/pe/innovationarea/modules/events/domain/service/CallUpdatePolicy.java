package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.LocalDate;

public final class CallUpdatePolicy {

    private CallUpdatePolicy() {
    }

    public static void validateUpdate(CallForApplications current, CallForApplications updated, EventEdition edition,
                                      boolean hasApplications, LocalDate today) {
        validateEditableStatus(current.status());
        validateDatesWithinEdition(updated, edition);
        if (current.status() == CallStatus.OPEN) {
            validateOpenUpdate(current, updated, edition, hasApplications, today);
        }
    }

    private static void validateEditableStatus(CallStatus status) {
        if (status == CallStatus.CLOSED || status == CallStatus.ARCHIVED) {
            throw new BusinessException("EVENT_CALL_NOT_EDITABLE", "Closed or archived calls cannot be edited");
        }
    }

    private static void validateDatesWithinEdition(CallForApplications call, EventEdition edition) {
        if (call.startDate().isBefore(edition.startDate()) || call.endDate().isAfter(edition.endDate())) {
            throw new BusinessException("EVENT_CALL_DATES_OUT_OF_EDITION", "Call dates must be within the event edition date range");
        }
    }

    private static void validateOpenUpdate(CallForApplications current, CallForApplications updated,
                                           EventEdition edition, boolean hasApplications, LocalDate today) {
        if (edition.status() != EventEditionStatus.OPEN) {
            throw new BusinessException("EVENT_CALL_OPEN_NOT_ALLOWED", "An open call can only be edited when its event edition is OPEN");
        }
        if (!updated.startDate().equals(current.startDate())) {
            throw new BusinessException("EVENT_CALL_START_DATE_LOCKED", "Open call start date cannot be changed");
        }
        if (updated.endDate().isBefore(current.endDate())) {
            throw new BusinessException("EVENT_CALL_END_DATE_REDUCTION_NOT_ALLOWED", "Open call end date cannot be reduced");
        }
        if (updated.endDate().isBefore(today)) {
            throw new BusinessException("EVENT_CALL_EXPIRED", "Open call end date cannot be in the past");
        }
        if (hasApplications && isMaxTeamSizeReduced(current.maxTeamSize(), updated.maxTeamSize())) {
            throw new BusinessException("EVENT_CALL_MAX_TEAM_SIZE_REDUCTION_NOT_ALLOWED",
                    "Max team size cannot be reduced when the call already has applications");
        }
    }

    private static boolean isMaxTeamSizeReduced(Integer current, Integer updated) {
        if (current == null || updated == null) {
            return false;
        }
        return updated < current;
    }
}
