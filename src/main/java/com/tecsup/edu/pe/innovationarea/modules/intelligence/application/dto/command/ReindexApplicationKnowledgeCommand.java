package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command;

import java.util.UUID;

public record ReindexApplicationKnowledgeCommand(UUID applicationId, UUID actorId) {
}
