package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import java.time.Instant;
import java.util.UUID;

public record ScheduleMentorSessionCommand(UUID projectId, UUID mentorId, Instant startsAt,
                                           int durationMinutes, MentorSession.Modality modality,
                                           String meetingUrl, String agenda) {
}
