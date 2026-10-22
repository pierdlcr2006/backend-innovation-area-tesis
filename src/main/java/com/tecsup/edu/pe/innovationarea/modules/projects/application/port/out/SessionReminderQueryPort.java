package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.SessionReminderCandidate;
import java.time.Instant;
import java.util.List;

public interface SessionReminderQueryPort {
    List<SessionReminderCandidate> dueBetween(Instant now, Instant until);
}
