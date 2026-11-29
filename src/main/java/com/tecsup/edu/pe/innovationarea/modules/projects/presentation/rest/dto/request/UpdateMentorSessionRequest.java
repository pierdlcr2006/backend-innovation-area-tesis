package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Schema(description = "Cambios parciales de una sesión programada. DONE requiere minutesText; CANCELLED cancela la sesión.")
public record UpdateMentorSessionRequest(
        Instant startsAt,
        @Min(15) @Max(240) Integer durationMinutes,
        MentorSession.Modality modality,
        @Size(max = 700) String meetingUrl,
        @Size(max = 2000) String agenda,
        MentorSession.Status status,
        Set<UUID> attendeeIds,
        @Size(max = 4000) String minutesText,
        @Size(max = 4000) String agreements,
        @Size(max = 2000) String attendeeNotes,
        @Size(max = 4000) String commitments,
        LocalDate followUpDate
) {
}
