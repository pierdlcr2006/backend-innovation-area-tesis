package com.tecsup.edu.pe.innovationarea.modules.events.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.LocalDate;

public final class EventEditionPeriodPolicy {

    private EventEditionPeriodPolicy() {
    }

    public static void validate(int year, EventPeriod period, LocalDate startDate, LocalDate endDate) {
        if (period == null || startDate == null || endDate == null) {
            return;
        }
        if (startDate.getYear() != year || endDate.getYear() != year) {
            throw new BusinessException("EVENT_EDITION_DATES_OUT_OF_YEAR",
                    "Edition dates must belong to the declared year");
        }
        LocalDate periodStart = periodStart(year, period);
        LocalDate periodEnd = periodEnd(year, period);
        if (startDate.isBefore(periodStart) || endDate.isAfter(periodEnd)) {
            throw new BusinessException("EVENT_EDITION_DATES_OUT_OF_PERIOD",
                    "Edition dates must be inside the declared institutional period");
        }
    }

    private static LocalDate periodStart(int year, EventPeriod period) {
        return switch (period) {
            case MID_YEAR -> LocalDate.of(year, 1, 1);
            case END_YEAR -> LocalDate.of(year, 7, 1);
        };
    }

    private static LocalDate periodEnd(int year, EventPeriod period) {
        return switch (period) {
            case MID_YEAR -> LocalDate.of(year, 6, 30);
            case END_YEAR -> LocalDate.of(year, 12, 31);
        };
    }
}
