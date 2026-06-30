package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.OAuth2ExchangeResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GoogleOAuth2LoginUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AuthCodeStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.service.InstitutionalEmailPolicy;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@Service
public class GoogleOAuth2LoginService implements GoogleOAuth2LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final AuthCodeStorePort authCodeStore;
    private final AuthTokenIssuer authTokenIssuer;
    private final InstitutionalEmailPolicy emailPolicy;
    private final Clock clock;
    private final String frontendCallbackUri;

    public GoogleOAuth2LoginService(
            UserRepositoryPort userRepository,
            RoleRepositoryPort roleRepository,
            AuthCodeStorePort authCodeStore,
            AuthTokenIssuer authTokenIssuer,
            Clock clock,
            AuthApplicationProperties authProperties
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.authCodeStore = authCodeStore;
        this.authTokenIssuer = authTokenIssuer;
        this.emailPolicy = new InstitutionalEmailPolicy(authProperties.allowedEmailDomains());
        this.clock = clock;
        this.frontendCallbackUri = authProperties.oauth2().frontendCallbackUri();
    }

    @Override
    @Transactional
    public OAuth2ExchangeResult handleGoogleLogin(String emailValue, String fullName, String googleId, String pictureUrl, String ipAddress, String userAgent) {
        Email email = new Email(emailValue);
        emailPolicy.ensureAllowed(email);

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> createGoogleUser(email, fullName, googleId));
        user.ensureCanAuthenticate();

        AuthResult authResult = authTokenIssuer.issue(user, ipAddress, userAgent);
        String code = UUID.randomUUID().toString();
        authCodeStore.store(code, authResult, Duration.ofSeconds(60));
        return new OAuth2ExchangeResult(code, frontendCallbackUri + "?code=" + code);
    }

    private User createGoogleUser(Email email, String fullName, String googleId) {
        var defaultRole = roleRepository.findByCode(new RoleCode("GUEST"))
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_DEFAULT_ROLE_NOT_FOUND", "Default role was not found"));
        return userRepository.save(User.googleUser(UserId.newId(), email, fullName, googleId, defaultRole, clock.instant()));
    }
}
