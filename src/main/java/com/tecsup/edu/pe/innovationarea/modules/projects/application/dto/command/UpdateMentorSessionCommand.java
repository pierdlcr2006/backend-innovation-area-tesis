package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record UpdateMentorSessionCommand(UUID projectId, UUID sessionId, UUID mentorId,
                                         Instant startsAt, Integer durationMinutes, MentorSession.Modality modality,
                                         String meetingUrl, String agenda, MentorSession.Status status,
                                         Set<UUID> attendeeIds, String minutesText, String agreements,
                                         String attendeeNotes, String commitments, LocalDate followUpDate) {
}
