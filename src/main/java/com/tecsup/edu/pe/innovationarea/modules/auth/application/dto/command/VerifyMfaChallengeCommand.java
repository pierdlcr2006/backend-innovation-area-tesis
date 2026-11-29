package com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command;

import java.util.UUID;

public record VerifyMfaChallengeCommand(UUID challengeId, String code, String ipAddress, String userAgent) {
}
