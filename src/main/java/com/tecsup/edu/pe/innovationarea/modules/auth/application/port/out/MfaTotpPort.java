package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

public interface MfaTotpPort {

    boolean verify(String base32Secret, String code);

    String otpauthUri(String issuer, String accountName, String base32Secret);
}
