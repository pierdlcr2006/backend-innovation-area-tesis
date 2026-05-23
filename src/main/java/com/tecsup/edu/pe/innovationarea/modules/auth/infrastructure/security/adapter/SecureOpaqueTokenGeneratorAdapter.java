package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.OpaqueTokenGeneratorPort;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class SecureOpaqueTokenGeneratorAdapter implements OpaqueTokenGeneratorPort {

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generate() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
