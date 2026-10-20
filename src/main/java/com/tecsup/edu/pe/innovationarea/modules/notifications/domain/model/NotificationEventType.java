package com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;

public enum NotificationEventType {
    APPLICATION_STATUS,
    TEAM_INVITATION,
    PROJECT_FEEDBACK,
    MENTOR_ASSIGNED,
    DELIVERABLE_SUBMITTED,
    SESSION_SCHEDULED,
    SESSION_REMINDER,
    PROJECT_DELAY_ALERT,
    REFERRAL_STATUS;

    public static NotificationEventType parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new BusinessException("NOTIFICATION_EVENT_INVALID",
                    "Evento inválido. Valores permitidos: " + java.util.Arrays.toString(values()));
        }
    }
}
