package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports;

import java.util.UUID;

public record ValidateUserImportCommand(
        String originalFileName,
        String contentType,
        long size,
        byte[] content,
        UUID actorId
) {
}
