package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command;

import java.util.UUID;

public record ReviewProjectApplicationCommand(
        UUID applicationId,
        String decision,
        Integer score,
        String comments,
        UUID actorId
) {
}
