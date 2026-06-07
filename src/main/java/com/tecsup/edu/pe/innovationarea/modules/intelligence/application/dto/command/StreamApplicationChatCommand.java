package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command;

import java.util.UUID;

public record StreamApplicationChatCommand(
        UUID sessionId,
        UUID actorId,
        String question,
        UUID applicationId,
        String campusCode
) {
}
