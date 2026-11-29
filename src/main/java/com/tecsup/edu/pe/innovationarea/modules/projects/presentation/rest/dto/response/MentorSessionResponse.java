package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Schema(description = "Sesión de asesoría con horario UTC, participantes, acta y acuerdos.")
public record MentorSessionResponse(UUID id, UUID projectId, UUID mentorId, Instant startsAt, Instant endsAt,
                                    int durationMinutes, String modality, String meetingUrl, String agenda,
                                    String status, Set<UUID> attendeeIds, String minutesText, String agreements,
                                    UUID minutesDocumentId, Instant createdAt, Instant updatedAt,
                                    String attendeeNotes, String commitments, LocalDate followUpDate) {
    public static MentorSessionResponse from(MentorSession session) {
        return new MentorSessionResponse(session.id(), session.projectId(), session.mentorId(), session.startsAt(),
                session.endsAt(), session.durationMinutes(), session.modality().name(), session.meetingUrl(),
                session.agenda(), session.status().name(), session.attendeeIds(), session.minutesText(),
                session.agreements(), session.minutesDocumentId(), session.createdAt(), session.updatedAt(),
                session.attendeeNotes(), session.commitments(), session.followUpDate());
    }
}
