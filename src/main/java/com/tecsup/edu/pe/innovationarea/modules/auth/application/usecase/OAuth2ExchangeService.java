package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.OAuth2ExchangeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AuthCodeStorePort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.InvalidCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class OAuth2ExchangeService implements OAuth2ExchangeUseCase {

    private final AuthCodeStorePort authCodeStore;

    public OAuth2ExchangeService(AuthCodeStorePort authCodeStore) {
        this.authCodeStore = authCodeStore;
    }

    @Override
    public AuthResult exchange(String code) {
        return authCodeStore.consume(code)
                .orElseThrow(() -> new InvalidCredentialsException("OAuth2 authorization code is invalid or expired"));
    }
}
