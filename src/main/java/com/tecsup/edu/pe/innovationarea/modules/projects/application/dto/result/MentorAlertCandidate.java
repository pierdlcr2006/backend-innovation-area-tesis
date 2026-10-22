package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MentorAlertCandidate(UUID mentorId, UUID projectId, String projectName,
                                   LocalDate oldestOverdueDate, Instant lastProgressAt,
                                   Instant lastFeedbackAt, Instant mentorshipStartedAt) {
}
