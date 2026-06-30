package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import java.util.List;

public interface MfaSecretGeneratorPort {

    String generateBase32Secret();

    List<String> generateRecoveryCodes(int count);
}
