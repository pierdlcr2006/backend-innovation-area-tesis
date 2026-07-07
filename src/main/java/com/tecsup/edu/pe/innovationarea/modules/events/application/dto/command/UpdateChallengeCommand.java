package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record UpdateChallengeCommand(
        UUID editionId,
        UUID challengeId,
        String title,
        String description,
        String problemStatement,
        String expectedOutcome,
        String sponsor,
        String innovationLineCode,
        UUID actorId
) {
}
