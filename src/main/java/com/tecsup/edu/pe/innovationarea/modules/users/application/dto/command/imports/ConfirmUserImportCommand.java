package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports;

import java.util.UUID;

public record ConfirmUserImportCommand(
        UUID batchId,
        UUID actorId
) {
}
