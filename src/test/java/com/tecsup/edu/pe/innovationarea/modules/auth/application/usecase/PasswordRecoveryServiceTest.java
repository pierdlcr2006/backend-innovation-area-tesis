package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.RequestPasswordResetCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.ResetPasswordCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordEncoderPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordResetTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.PasswordResetToken;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.mail.EmailSenderPort;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PasswordRecoveryServiceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-29T20:00:00Z"), ZoneOffset.UTC);

    @Test
    void requestResetDoesNotSendEmailForGoogleOnlyUser() {
        UserRepositoryPort userRepository = mock(UserRepositoryPort.class);
        PasswordResetTokenRepositoryPort tokenRepository = mock(PasswordResetTokenRepositoryPort.class);
        EmailSenderPort emailSender = mock(EmailSenderPort.class);

        when(userRepository.findByEmail(new Email("user@tecsup.edu.pe")))
                .thenReturn(Optional.of(user(AuthProvider.GOOGLE, null)));

        var service = new RequestPasswordResetService(
                userRepository,
                tokenRepository,
                mock(OpaqueTokenGeneratorPort.class),
                mock(TokenHashingPort.class),
                emailSender,
                properties(),
                CLOCK
        );

        var result = service.requestReset(new RequestPasswordResetCommand("user@tecsup.edu.pe", "127.0.0.1", "JUnit"));

        assertThat(result.message()).isEqualTo(RequestPasswordResetService.GENERIC_RESPONSE);
        verify(tokenRepository, never()).save(any());
        verify(emailSender, never()).send(any());
    }

    @Test
    void resetChangesPasswordAndRevokesActiveSessions() {
        UUID userId = UUID.randomUUID();
        UserRepositoryPort userRepository = mock(UserRepositoryPort.class);
        PasswordResetTokenRepositoryPort tokenRepository = mock(PasswordResetTokenRepositoryPort.class);
        PasswordEncoderPort passwordEncoder = mock(PasswordEncoderPort.class);
        TokenHashingPort tokenHashing = mock(TokenHashingPort.class);
        RefreshTokenRepositoryPort refreshTokenRepository = mock(RefreshTokenRepositoryPort.class);
        SessionStorePort sessionStore = mock(SessionStorePort.class);

        User user = user(userId, AuthProvider.LOCAL, "$2a$old-hash");
        PasswordResetToken token = PasswordResetToken.create(user.id(), "hashed-token", CLOCK.instant().plusSeconds(900), CLOCK.instant(), "127.0.0.1", "JUnit");

        when(tokenHashing.hash("raw-token")).thenReturn("hashed-token");
        when(tokenRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(token));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("NuevaClave123", "$2a$old-hash")).thenReturn(false);
        when(passwordEncoder.encode("NuevaClave123")).thenReturn("$2a$new-hash");
        when(refreshTokenRepository.findActiveSessionIdsByUserId(userId)).thenReturn(Set.of("session-1", "session-2"));

        var service = new ResetPasswordService(
                tokenRepository,
                userRepository,
                passwordEncoder,
                tokenHashing,
                refreshTokenRepository,
                sessionStore,
                CLOCK
        );

        var result = service.reset(new ResetPasswordCommand("raw-token", "NuevaClave123"));

        assertThat(result.message()).isEqualTo("Contrasena actualizada correctamente.");
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().passwordHash()).isEqualTo("$2a$new-hash");
        verify(refreshTokenRepository).revokeAllByUserId(userId);
        verify(sessionStore).revoke("session-1");
        verify(sessionStore).revoke("session-2");
    }

    private AuthApplicationProperties properties() {
        return new AuthApplicationProperties(
                Set.of("tecsup.edu.pe"),
                new AuthApplicationProperties.OAuth2("http://localhost/callback", "http://localhost/login"),
                new AuthApplicationProperties.Mfa(true, Set.of("ADMIN"), 5, 5, "TECSUP Innovation", "test-mfa-key"),
                new AuthApplicationProperties.PasswordReset("http://localhost:5173/auth/reset-password", 15)
        );
    }

    private User user(AuthProvider provider, String passwordHash) {
        return user(UUID.randomUUID(), provider, passwordHash);
    }

    private User user(UUID id, AuthProvider provider, String passwordHash) {
        return new User(
                new UserId(id),
                new Email("user@tecsup.edu.pe"),
                passwordHash,
                "Test User",
                provider,
                provider == AuthProvider.GOOGLE ? "google-id" : null,
                UserStatus.ACTIVE,
                Set.of(),
                CLOCK.instant(),
                CLOCK.instant(),
                null
        );
    }
}
