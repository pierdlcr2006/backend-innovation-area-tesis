package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.security.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.MfaSecretProtectorPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class AesGcmMfaSecretProtectorAdapter implements MfaSecretProtectorPort {

    private static final String VERSION = "v1";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final SecureRandom secureRandom = new SecureRandom();
    private final AuthApplicationProperties authProperties;

    public AesGcmMfaSecretProtectorAdapter(AuthApplicationProperties authProperties) {
        this.authProperties = authProperties;
    }

    @Override
    public String protect(String rawSecret) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(rawSecret.getBytes(StandardCharsets.UTF_8));
            return VERSION + ":" + Base64.getEncoder().encodeToString(iv) + ":" + Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception exception) {
            throw new BusinessException("AUTH_MFA_SECRET_PROTECTION_FAILED", "Unable to protect MFA secret");
        }
    }

    @Override
    public String reveal(String protectedSecret) {
        try {
            String[] parts = protectedSecret.split(":");
            if (parts.length != 3 || !VERSION.equals(parts[0])) {
                throw new IllegalArgumentException("Unsupported MFA secret format");
            }
            byte[] iv = Base64.getDecoder().decode(parts[1]);
            byte[] encrypted = Base64.getDecoder().decode(parts[2]);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new BusinessException("AUTH_MFA_SECRET_REVEAL_FAILED", "Unable to reveal MFA secret");
        }
    }

    private SecretKeySpec secretKey() throws Exception {
        String configuredKey = authProperties.mfa().encryptionKey();
        if (configuredKey == null || configuredKey.isBlank()) {
            throw new BusinessException("AUTH_MFA_ENCRYPTION_KEY_MISSING", "MFA encryption key is not configured");
        }
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(configuredKey.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(digest, "AES");
    }
}
