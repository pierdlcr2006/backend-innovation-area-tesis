package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command;

import java.util.UUID;

public record StreamProjectChatCommand(
        UUID sessionId,
        UUID actorId,
        String question,
        UUID projectId,
        String campusCode
) {
}
