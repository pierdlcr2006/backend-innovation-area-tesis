package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.TokenResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;

public interface TokenGeneratorPort {

    TokenResult generateAccessToken(User user, String sessionId);
}
