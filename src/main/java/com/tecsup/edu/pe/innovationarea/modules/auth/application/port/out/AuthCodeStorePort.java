package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.AuthResult;

import java.time.Duration;
import java.util.Optional;

public interface AuthCodeStorePort {

    void store(String code, AuthResult authResult, Duration ttl);

    Optional<AuthResult> consume(String code);
}
