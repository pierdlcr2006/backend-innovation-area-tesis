package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.request;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.MentorSession;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.Instant;

@Schema(description = "Datos de una sesión de asesoría; startsAt se expresa en UTC (ISO 8601).")
public record ScheduleMentorSessionRequest(
        @NotNull Instant startsAt,
        @Min(15) @Max(240) int durationMinutes,
        @NotNull MentorSession.Modality modality,
        @Size(max = 700) String meetingUrl,
        @NotBlank @Size(max = 2000) String agenda
) {
}
