package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Locale;

final class EventUseCaseSupport {

    private EventUseCaseSupport() {
    }

    static <E extends Enum<E>> E parseEnum(String value, Class<E> type) {
        if (value == null || value.isBlank()) {
            throw new BusinessException("EVENT_INVALID_ENUM_VALUE", "Required enum value is missing");
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("EVENT_INVALID_ENUM_VALUE", "Invalid " + type.getSimpleName() + " value: " + value);
        }
    }

    static <E extends Enum<E>> E parseEnumOrDefault(String value, Class<E> type, E defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return parseEnum(value, type);
    }

    static <E extends Enum<E>> E parseInitialStatus(String value, Class<E> type, E initialStatus) {
        E status = parseEnumOrDefault(value, type, initialStatus);
        if (status != initialStatus) {
            throw new BusinessException("EVENT_INITIAL_STATUS_NOT_ALLOWED", "New event records must start as " + initialStatus);
        }
        return status;
    }
}
