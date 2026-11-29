package com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command;

import java.util.UUID;

public record ChangeChallengeStatusCommand(
        UUID editionId,
        UUID challengeId,
        String status,
        UUID actorId
) {
}
