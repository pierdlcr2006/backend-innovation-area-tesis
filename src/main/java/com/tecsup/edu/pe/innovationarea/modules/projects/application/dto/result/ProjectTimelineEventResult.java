package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result;

import java.time.Instant;
import java.util.UUID;

public record ProjectTimelineEventResult(
        UUID id,
        String type,
        String description,
        UUID actorId,
        ProjectTimelineActorResult actor,
        Instant occurredAt
) {
}
