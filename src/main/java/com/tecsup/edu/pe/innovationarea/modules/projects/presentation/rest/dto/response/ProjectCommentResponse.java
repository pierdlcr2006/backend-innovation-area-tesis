package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.UUID;

public record ProjectCommentResponse(
        UUID id,
        UUID authorId,
        String content,
        @Schema(description = "Tipo del comentario: GENERAL o MENTOR_FEEDBACK.") String kind,
        Instant createdAt,
        @Schema(description = "Fecha de última edición; null si conserva su texto original.") Instant editedAt
) {
}
