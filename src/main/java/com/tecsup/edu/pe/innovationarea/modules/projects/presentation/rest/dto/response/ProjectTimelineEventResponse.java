package com.tecsup.edu.pe.innovationarea.modules.projects.presentation.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ProjectTimelineEventResponse(
        UUID id,
        String type,
        String description,
        UUID actorId,
        ProjectTimelineActorResponse actor,
        Instant occurredAt
) {
}
