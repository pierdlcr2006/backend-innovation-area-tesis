package com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command;

import java.util.UUID;

public record UpdateInnovationLineCommand(UUID id, String name, String description, boolean active, UUID actorId) {
}
