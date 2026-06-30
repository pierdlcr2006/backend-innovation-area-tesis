package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RequestPasswordResetCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MessageResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RequestPasswordResetUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordResetTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.PasswordResetToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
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

@Service
public class RequestPasswordResetService implements RequestPasswordResetUseCase {

    public static final String GENERIC_RESPONSE = "Si el correo existe, enviaremos instrucciones de recuperacion.";

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestPasswordResetService.class);

    private final UserRepositoryPort userRepository;
    private final PasswordResetTokenRepositoryPort tokenRepository;
    private final OpaqueTokenGeneratorPort tokenGenerator;
    private final TokenHashingPort tokenHashing;
    private final EmailSenderPort emailSender;
    private final AuthApplicationProperties authProperties;
    private final Clock clock;

    public RequestPasswordResetService(
            UserRepositoryPort userRepository,
            PasswordResetTokenRepositoryPort tokenRepository,
            OpaqueTokenGeneratorPort tokenGenerator,
            TokenHashingPort tokenHashing,
            EmailSenderPort emailSender,
            AuthApplicationProperties authProperties,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenHashing = tokenHashing;
        this.emailSender = emailSender;
        this.authProperties = authProperties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MessageResult requestReset(RequestPasswordResetCommand command) {
        userRepository.findByEmail(new Email(command.email()))
                .filter(user -> user.provider() == AuthProvider.LOCAL && user.passwordHash() != null)
                .filter(user -> user.status() == UserStatus.ACTIVE)
                .ifPresent(user -> {
                    Instant now = clock.instant();
                    String rawToken = tokenGenerator.generate();
                    Instant expiresAt = now.plus(Duration.ofMinutes(authProperties.passwordReset().tokenTtlMinutes()));
                    tokenRepository.save(PasswordResetToken.create(
                            user.id(),
                            tokenHashing.hash(rawToken),
                            expiresAt,
                            now,
                            command.ipAddress(),
                            command.userAgent()
                    ));
                    sendResetEmail(user.email().value(), user.fullName(), rawToken, expiresAt);
                });

        return new MessageResult(GENERIC_RESPONSE);
    }

    private void sendResetEmail(String email, String fullName, String rawToken, Instant expiresAt) {
        String resetUrl = UriComponentsBuilder
                .fromUriString(authProperties.passwordReset().frontendResetUrl())
                .queryParam("token", rawToken)
                .build()
                .toUriString();
        String textBody = """
                Hola %s,

                Recibimos una solicitud para restablecer tu contrasena del sistema de innovacion TECSUP.
                Ingresa al siguiente enlace antes de %s:

                %s

                Si no solicitaste este cambio, puedes ignorar este correo.
                """.formatted(fullName, expiresAt, resetUrl);
        String htmlBody = """
                <p>Hola %s,</p>
                <p>Recibimos una solicitud para restablecer tu contrasena del sistema de innovacion TECSUP.</p>
                <p><a href="%s">Restablecer contrasena</a></p>
                <p>Este enlace expira en %s.</p>
                <p>Si no solicitaste este cambio, puedes ignorar este correo.</p>
                """.formatted(escape(fullName), resetUrl, expiresAt);

        try {
            emailSender.send(new EmailMessage(email, "Recuperacion de contrasena - TECSUP Innovacion", htmlBody, textBody));
        } catch (RuntimeException exception) {
            LOGGER.warn("Password reset email could not be sent for {}", email, exception);
        }
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
