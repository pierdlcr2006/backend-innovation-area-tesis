package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

import java.util.UUID;

public record DisableMfaCommand(UUID actorId, String code) {
}
