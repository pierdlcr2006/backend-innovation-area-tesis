package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.AccountActivationOutboxMessage;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AccountActivationOutboxPort {

    void enqueue(UUID userId, Email email, String fullName, Instant now);

    List<AccountActivationOutboxMessage> findPending(int limit, Instant now);

    void markSent(UUID messageId, Instant now);

    void markFailed(UUID messageId, String errorMessage, Instant nextAttemptAt, int maxAttempts);
}
