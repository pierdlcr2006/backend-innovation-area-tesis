package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.ResetPasswordCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.MessageResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ResetPasswordUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordEncoderPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PasswordResetTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RefreshTokenRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.SessionStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenHashingPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.service.PasswordPolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ResetPasswordService implements ResetPasswordUseCase {

    private final PasswordResetTokenRepositoryPort tokenRepository;
    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenHashingPort tokenHashing;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final SessionStorePort sessionStore;
    private final Clock clock;
    private final PasswordPolicy passwordPolicy = new PasswordPolicy();

    public ResetPasswordService(
            PasswordResetTokenRepositoryPort tokenRepository,
            UserRepositoryPort userRepository,
            PasswordEncoderPort passwordEncoder,
            TokenHashingPort tokenHashing,
            RefreshTokenRepositoryPort refreshTokenRepository,
            SessionStorePort sessionStore,
            Clock clock
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenHashing = tokenHashing;
        this.refreshTokenRepository = refreshTokenRepository;
        this.sessionStore = sessionStore;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MessageResult reset(ResetPasswordCommand command) {
        var now = clock.instant();
        var token = tokenRepository.findByTokenHash(tokenHashing.hash(command.token()))
                .orElseThrow(() -> new BusinessException("AUTH_PASSWORD_RESET_TOKEN_INVALID", "Password reset token is invalid"));
        token.ensureUsable(now);

        var user = userRepository.findById(token.userId().value())
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
        if (user.provider() != AuthProvider.LOCAL) {
            throw new BusinessException("AUTH_PASSWORD_RESET_NOT_ALLOWED", "Password reset is not allowed for this user");
        }
        boolean activation = user.passwordHash() == null && user.status() == UserStatus.PENDING;
        boolean passwordReset = user.passwordHash() != null && user.status() == UserStatus.ACTIVE;
        if (!activation && !passwordReset) {
            throw new BusinessException("AUTH_PASSWORD_RESET_NOT_ALLOWED", "Password reset is not allowed for this user");
        }
        if (!passwordPolicy.isStrong(command.newPassword())) {
            throw new BusinessException("AUTH_PASSWORD_WEAK", "Password must have at least 10 characters, uppercase, lowercase and a number");
        }
        if (user.passwordHash() != null && passwordEncoder.matches(command.newPassword(), user.passwordHash())) {
            throw new BusinessException("AUTH_PASSWORD_REUSED", "New password must be different from the current password");
        }

        var activeSessionIds = refreshTokenRepository.findActiveSessionIdsByUserId(user.id().value());
        String encodedPassword = passwordEncoder.encode(command.newPassword());
        userRepository.save(activation ? user.activateWithPassword(encodedPassword, now) : user.changePassword(encodedPassword, now));
        tokenRepository.save(token.markUsed(now));
        refreshTokenRepository.revokeAllByUserId(user.id().value());
        activeSessionIds.forEach(sessionStore::revoke);

        return new MessageResult("Contrasena actualizada correctamente.");
    }
}
