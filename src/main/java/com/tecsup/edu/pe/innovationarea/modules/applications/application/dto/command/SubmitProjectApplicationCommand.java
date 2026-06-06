package com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command;

import java.util.UUID;

public record SubmitProjectApplicationCommand(UUID applicationId, UUID actorId) {
}
