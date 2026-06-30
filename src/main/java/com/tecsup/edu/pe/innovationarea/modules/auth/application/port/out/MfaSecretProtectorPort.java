package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

public interface MfaSecretProtectorPort {

    String protect(String rawSecret);

    String reveal(String protectedSecret);
}
