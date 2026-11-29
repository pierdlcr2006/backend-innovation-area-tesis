package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretGeneratorPort;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Component
public class SecureMfaSecretGeneratorAdapter implements MfaSecretGeneratorPort {

    private static final String RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateBase32Secret() {
        byte[] secret = new byte[20];
        secureRandom.nextBytes(secret);
        return Base32Codec.encode(secret);
    }

    @Override
    public List<String> generateRecoveryCodes(int count) {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            codes.add(randomBlock(4) + "-" + randomBlock(4) + "-" + randomBlock(4));
        }
        return codes;
    }

    private String randomBlock(int length) {
        StringBuilder result = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            result.append(RECOVERY_ALPHABET.charAt(secureRandom.nextInt(RECOVERY_ALPHABET.length())));
        }
        return result.toString();
    }
}
