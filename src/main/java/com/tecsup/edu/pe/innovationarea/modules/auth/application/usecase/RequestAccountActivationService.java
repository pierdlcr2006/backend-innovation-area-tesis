package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RequestAccountActivationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordResetTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.PasswordResetToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailMessage;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class RequestAccountActivationService implements RequestAccountActivationUseCase {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestAccountActivationService.class);

    private final PasswordResetTokenRepositoryPort tokenRepository;
    private final OpaqueTokenGeneratorPort tokenGenerator;
    private final TokenHashingPort tokenHashing;
    private final EmailSenderPort emailSender;
    private final AuthApplicationProperties authProperties;
    private final Clock clock;

    public RequestAccountActivationService(
            PasswordResetTokenRepositoryPort tokenRepository,
            OpaqueTokenGeneratorPort tokenGenerator,
            TokenHashingPort tokenHashing,
            EmailSenderPort emailSender,
            AuthApplicationProperties authProperties,
            Clock clock
    ) {
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenHashing = tokenHashing;
        this.emailSender = emailSender;
        this.authProperties = authProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void requestActivation(UUID userId, String email, String fullName) {
        LOGGER.info("Account activation requested for userId={}, email={}", userId, email);
        Instant now = clock.instant();
        String rawToken = tokenGenerator.generate();
        Instant expiresAt = now.plus(Duration.ofMinutes(authProperties.passwordReset().tokenTtlMinutes()));
        tokenRepository.save(PasswordResetToken.create(
                new UserId(userId),
                tokenHashing.hash(rawToken),
                expiresAt,
                now,
                null,
                null
        ));
        sendActivationEmail(email, fullName, rawToken, expiresAt);
    }

    private void sendActivationEmail(String email, String fullName, String rawToken, Instant expiresAt) {
        String activationUrl = UriComponentsBuilder
                .fromUriString(authProperties.passwordReset().frontendResetUrl())
                .queryParam("token", rawToken)
                .build()
                .toUriString();
        String textBody = """
                Hola %s,

                Se creo tu cuenta local en el sistema de innovacion TECSUP.
                Define tu contrasena antes de %s ingresando al siguiente enlace:

                %s

                Si no esperabas esta invitacion, puedes ignorar este correo.
                """.formatted(fullName, expiresAt, activationUrl);
        String htmlBody = """
                <p>Hola %s,</p>
                <p>Se creo tu cuenta local en el sistema de innovacion TECSUP.</p>
                <p><a href="%s">Crear contrasena</a></p>
                <p>Este enlace expira en %s.</p>
                <p>Si no esperabas esta invitacion, puedes ignorar este correo.</p>
                """.formatted(escape(fullName), activationUrl, expiresAt);

        try {
            emailSender.send(new EmailMessage(email, "Activacion de cuenta - TECSUP Innovacion", htmlBody, textBody));
        } catch (RuntimeException exception) {
            LOGGER.warn("Account activation email could not be sent for {}", email, exception);
        }
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
