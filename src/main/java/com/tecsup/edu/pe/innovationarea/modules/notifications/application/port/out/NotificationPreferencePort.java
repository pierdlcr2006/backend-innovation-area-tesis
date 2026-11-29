package com.tecsup.edu.pe.innovationarea.modules.notifications.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationEventType;
import com.tecsup.edu.pe.innovationarea.modules.notifications.domain.model.NotificationPreference;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface NotificationPreferencePort {

    boolean enabled(UUID userId, NotificationEventType eventType);

    List<NotificationPreference> list(UUID userId);

    void set(UUID userId, NotificationEventType eventType, boolean enabled, Instant now);
}
