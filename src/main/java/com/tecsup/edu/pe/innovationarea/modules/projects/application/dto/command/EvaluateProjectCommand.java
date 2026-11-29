package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.math.BigDecimal;
import java.util.UUID;

public record EvaluateProjectCommand(
        UUID projectId,
        BigDecimal score,
        String comments,
        UUID actorId
) {
}
