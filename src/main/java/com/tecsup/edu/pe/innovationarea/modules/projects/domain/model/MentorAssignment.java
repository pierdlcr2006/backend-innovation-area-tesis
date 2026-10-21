package com.tecsup.edu.pe.innovationarea.modules.projects.domain.model;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.time.Instant;
import java.util.UUID;

public record MentorAssignment(UUID id, UUID projectId, String projectName, UUID mentorId, UUID assignedBy,
                               Status status, Instant assignedAt, Instant respondedAt) {
    public enum Status { PENDING, ACCEPTED, REJECTED, SUPERSEDED }

    public static MentorAssignment pending(UUID projectId, String projectName, UUID mentorId, UUID assignedBy, Instant now) {
        return new MentorAssignment(UUID.randomUUID(), projectId, projectName, mentorId, assignedBy, Status.PENDING, now, null);
    }

    public MentorAssignment respond(UUID actorId, boolean accept, Instant now) {
        if (!mentorId.equals(actorId)) {
            throw new BusinessException("MENTOR_ASSIGNMENT_FORBIDDEN", "Solo el docente asignado puede responder la invitación de mentoría");
        }
        if (status != Status.PENDING) {
            throw new BusinessException("MENTOR_ASSIGNMENT_ALREADY_ANSWERED", "La asignación de mentoría ya fue respondida");
        }
        return new MentorAssignment(id, projectId, projectName, mentorId, assignedBy,
                accept ? Status.ACCEPTED : Status.REJECTED, assignedAt, now);
    }
}
