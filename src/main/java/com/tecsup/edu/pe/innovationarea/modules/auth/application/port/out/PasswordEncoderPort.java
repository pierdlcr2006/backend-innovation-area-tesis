package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

public interface PasswordEncoderPort {

    String encode(String rawValue);

    boolean matches(String rawValue, String encodedValue);
}
