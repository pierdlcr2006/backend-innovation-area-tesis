package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.TokenGeneratorPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.jwt.JwtTokenProvider;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenGeneratorAdapter implements TokenGeneratorPort {

    private final JwtTokenProvider jwtTokenProvider;

    public JwtTokenGeneratorAdapter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public TokenResult generateAccessToken(User user, String sessionId) {
        return jwtTokenProvider.generate(user, sessionId);
    }
}
