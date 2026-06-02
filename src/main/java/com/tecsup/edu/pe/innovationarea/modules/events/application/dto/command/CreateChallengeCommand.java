package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record CreateChallengeCommand(
        UUID editionId,
        String title,
        String description,
        String problemStatement,
        String expectedOutcome,
        String sponsor,
        String innovationLineCode,
        String status,
        UUID actorId
) {
}
