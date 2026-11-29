package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record SessionReminderCandidate(UUID sessionId, UUID projectId, UUID mentorId,
                                       String projectName, Instant startsAt) {
}
