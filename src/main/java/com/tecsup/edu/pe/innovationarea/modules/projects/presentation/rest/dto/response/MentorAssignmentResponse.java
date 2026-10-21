package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorAssignment;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "Invitación de mentoría. Solo ACCEPTED habilita el acceso al proyecto.")
public record MentorAssignmentResponse(UUID id, UUID projectId, String projectName, UUID mentorId, UUID assignedBy,
                                       String status, Instant assignedAt, Instant respondedAt) {
    public static MentorAssignmentResponse from(MentorAssignment assignment) {
        return new MentorAssignmentResponse(assignment.id(), assignment.projectId(), assignment.projectName(), assignment.mentorId(),
                assignment.assignedBy(), assignment.status().name(), assignment.assignedAt(), assignment.respondedAt());
    }
}
