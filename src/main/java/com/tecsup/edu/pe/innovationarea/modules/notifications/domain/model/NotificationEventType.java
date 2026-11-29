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
    REFERRAL_STATUS,
    APPLICATION_SUBMITTED,
    MENTOR_ASSIGNMENT_RESPONDED,
    TEAM_INVITATION_RESPONDED,
    SESSION_CANCELLED,
    SESSION_COMPLETED,
    APPLICANT_ACCESS_REQUESTED,
    APPLICANT_ACCESS_DECIDED;

    public static NotificationEventType parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new BusinessException("NOTIFICATION_EVENT_INVALID",
                    "Evento inválido. Valores permitidos: " + java.util.Arrays.toString(values()));
        }
    }
}
