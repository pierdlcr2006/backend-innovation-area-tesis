package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import java.util.UUID;

public interface SessionReminderDeliveryPort {
    void sendOnce(UUID recipientId, SessionReminderCandidate session);
}
