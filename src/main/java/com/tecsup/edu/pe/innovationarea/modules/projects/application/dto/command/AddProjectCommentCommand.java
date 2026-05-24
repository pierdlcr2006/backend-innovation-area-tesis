package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record AddProjectCommentCommand(
        UUID projectId,
        String content,
        UUID actorId
) {
}
