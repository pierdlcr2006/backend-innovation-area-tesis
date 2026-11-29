package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record MentorSession(UUID id, UUID projectId, UUID mentorId, Instant startsAt, int durationMinutes,
                            Modality modality, String meetingUrl, String agenda, Status status,
                            Set<UUID> attendeeIds, String minutesText, String agreements, UUID minutesDocumentId,
                            Instant createdAt, Instant updatedAt, String attendeeNotes, String commitments, LocalDate followUpDate) {
    public enum Modality { ONLINE, IN_PERSON, HYBRID }
    public enum Status { SCHEDULED, DONE, CANCELLED }

    public MentorSession {
        attendeeIds = attendeeIds == null ? Set.of() : Set.copyOf(attendeeIds);
    }

    public static MentorSession schedule(UUID projectId, UUID mentorId, Instant startsAt, int durationMinutes,
                                         Modality modality, String meetingUrl, String agenda, Instant now) {
        validateSchedule(startsAt, durationMinutes, modality, meetingUrl, agenda, now);
        return new MentorSession(UUID.randomUUID(), projectId, mentorId, startsAt, durationMinutes,
                modality, blankToNull(meetingUrl), agenda.trim(), Status.SCHEDULED, Set.of(),
                null, null, null, now, now, null, null, null);
    }

    public MentorSession revise(UUID actorId, Instant nextStart, Integer nextDuration, Modality nextModality,
                                String nextMeetingUrl, String nextAgenda, Status nextStatus,
                                Set<UUID> nextAttendees, String nextMinutes, String nextAgreements,
                                UUID nextMinutesDocumentId, Instant now) {
        return revise(actorId, nextStart, nextDuration, nextModality, nextMeetingUrl, nextAgenda, nextStatus,
                nextAttendees, nextMinutes, nextAgreements, nextMinutesDocumentId, now, null, null, null);
    }

    public MentorSession revise(UUID actorId, Instant nextStart, Integer nextDuration, Modality nextModality,
                                String nextMeetingUrl, String nextAgenda, Status nextStatus,
                                Set<UUID> nextAttendees, String nextMinutes, String nextAgreements,
                                UUID nextMinutesDocumentId, Instant now, String nextAttendeeNotes,
                                String nextCommitments, LocalDate nextFollowUpDate) {
        if (!mentorId.equals(actorId)) {
            throw new BusinessException("MENTOR_SESSION_FORBIDDEN", "Solo el mentor de la sesión puede modificarla");
        }
        if (status != Status.SCHEDULED) {
            throw new BusinessException("MENTOR_SESSION_CLOSED", "La sesión finalizada o cancelada no puede modificarse");
        }
        Status resultingStatus = nextStatus == null ? Status.SCHEDULED : nextStatus;
        Instant start = nextStart == null ? startsAt : nextStart;
        int duration = nextDuration == null ? durationMinutes : nextDuration;
        Modality mode = nextModality == null ? modality : nextModality;
        String url = nextMeetingUrl == null ? meetingUrl : nextMeetingUrl;
        String text = nextAgenda == null ? agenda : nextAgenda;
        if (resultingStatus == Status.SCHEDULED) {
            validateSchedule(start, duration, mode, url, text, now);
        } else if (resultingStatus == Status.DONE && (nextMinutes == null || nextMinutes.isBlank())) {
            throw new BusinessException("MENTOR_SESSION_MINUTES_REQUIRED", "El acta es obligatoria para finalizar la sesión");
        }
        if (nextAttendeeNotes != null || nextCommitments != null || nextFollowUpDate != null) {
            if (resultingStatus != Status.DONE || blankToNull(nextAttendeeNotes) == null
                    || blankToNull(nextCommitments) == null) {
                throw new BusinessException("MENTOR_SESSION_STRUCTURED_MINUTES_INVALID",
                        "Para cerrar con acta completa, registra los asistentes y los compromisos");
            }
        }
        return new MentorSession(id, projectId, mentorId, start, duration, mode, blankToNull(url), text.trim(),
                resultingStatus, nextAttendees == null ? attendeeIds : nextAttendees,
                nextMinutes == null ? minutesText : nextMinutes.trim(),
                nextAgreements == null ? agreements : nextAgreements.trim(),
                nextMinutesDocumentId == null ? minutesDocumentId : nextMinutesDocumentId, createdAt, now,
                blankToNull(nextAttendeeNotes), blankToNull(nextCommitments), nextFollowUpDate);
    }

    public Instant endsAt() {
        return startsAt.plusSeconds(durationMinutes * 60L);
    }

    public MentorSession attachMinutesDocument(UUID actorId, UUID documentId, Instant now) {
        if (!mentorId.equals(actorId) || status == Status.CANCELLED || minutesDocumentId != null) {
            throw new BusinessException("MENTOR_SESSION_FILE_CLOSED", "Solo puedes adjuntar un acta a tu sesión y cargarla una vez");
        }
        return new MentorSession(id, projectId, mentorId, startsAt, durationMinutes, modality, meetingUrl,
                agenda, status, attendeeIds, minutesText, agreements, documentId, createdAt, now, attendeeNotes, commitments, followUpDate);
    }

    private static void validateSchedule(Instant startsAt, int duration, Modality modality,
                                         String meetingUrl, String agenda, Instant now) {
        if (startsAt == null || !startsAt.isAfter(now)) {
            throw new BusinessException("MENTOR_SESSION_START_INVALID", "La sesión debe comenzar en una fecha futura");
        }
        if (duration < 15 || duration > 240) {
            throw new BusinessException("MENTOR_SESSION_DURATION_INVALID", "La duración debe estar entre 15 y 240 minutos");
        }
        if (modality == null) {
            throw new BusinessException("MENTOR_SESSION_MODALITY_REQUIRED", "La modalidad es obligatoria");
        }
        if (modality != Modality.IN_PERSON && (meetingUrl == null || meetingUrl.isBlank())) {
            throw new BusinessException("MENTOR_SESSION_LINK_REQUIRED", "La sesión virtual o híbrida requiere un enlace");
        }
        if (agenda == null || agenda.isBlank() || agenda.length() > 2000) {
            throw new BusinessException("MENTOR_SESSION_AGENDA_INVALID", "La agenda debe tener entre 1 y 2000 caracteres");
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
