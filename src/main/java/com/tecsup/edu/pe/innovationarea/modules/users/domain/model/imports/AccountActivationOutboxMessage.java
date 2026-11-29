package com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports;

import java.time.Instant;
import java.util.UUID;

public record AccountActivationOutboxMessage(
        UUID id,
        UUID userId,
        String email,
        String fullName,
        AccountActivationOutboxStatus status,
        int attempts,
        String lastError,
        Instant nextAttemptAt,
        Instant createdAt,
        Instant sentAt
) {
}
