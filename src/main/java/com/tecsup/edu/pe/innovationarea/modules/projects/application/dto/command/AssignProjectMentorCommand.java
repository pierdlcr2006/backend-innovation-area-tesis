package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record AssignProjectMentorCommand(
        UUID projectId,
        UUID mentorId,
        UUID actorId
) {
}
