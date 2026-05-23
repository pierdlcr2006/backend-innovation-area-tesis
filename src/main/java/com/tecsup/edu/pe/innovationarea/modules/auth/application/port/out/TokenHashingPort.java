package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

public interface TokenHashingPort {

    String hash(String token);
}
