package com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;

public enum NotificationEventType {
    APPLICATION_STATUS,
    TEAM_INVITATION,
    PROJECT_FEEDBACK;

    public static NotificationEventType parse(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (NullPointerException | IllegalArgumentException exception) {
            throw new BusinessException("NOTIFICATION_EVENT_INVALID", "Evento inválido: use APPLICATION_STATUS, TEAM_INVITATION o PROJECT_FEEDBACK");
        }
    }
}
