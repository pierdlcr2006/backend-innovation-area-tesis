package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.outbox;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RequestAccountActivationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.config.UserImportProperties;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.AccountActivationOutboxPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;

@Component
@ConditionalOnProperty(prefix = "users.imports", name = "outbox-enabled", havingValue = "true", matchIfMissing = true)
public class AccountActivationOutboxScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountActivationOutboxScheduler.class);

    private final AccountActivationOutboxPort outbox;
    private final RequestAccountActivationUseCase accountActivationUseCase;
    private final UserImportProperties properties;
    private final Clock clock;

    public AccountActivationOutboxScheduler(
            AccountActivationOutboxPort outbox,
            RequestAccountActivationUseCase accountActivationUseCase,
            UserImportProperties properties,
            Clock clock
    ) {
        this.outbox = outbox;
        this.accountActivationUseCase = accountActivationUseCase;
        this.properties = properties;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${users.imports.outbox-fixed-delay-ms:10000}")
    public void processPendingActivations() {
        var now = clock.instant();
        var messages = outbox.findPending(properties.outboxBatchSize(), now);
        for (var message : messages) {
            try {
                accountActivationUseCase.requestActivation(message.userId(), message.email(), message.fullName());
                outbox.markSent(message.id(), clock.instant());
            } catch (RuntimeException exception) {
                LOGGER.warn("Account activation outbox message {} failed", message.id(), exception);
                outbox.markFailed(
                        message.id(),
                        exception.getMessage(),
                        clock.instant().plus(retryDelay(message.attempts())),
                        properties.outboxMaxAttempts()
                );
            }
        }
    }

    private Duration retryDelay(int attempts) {
        long minutes = Math.min(60, Math.max(1, attempts + 1L));
        return Duration.ofMinutes(minutes);
    }
}
