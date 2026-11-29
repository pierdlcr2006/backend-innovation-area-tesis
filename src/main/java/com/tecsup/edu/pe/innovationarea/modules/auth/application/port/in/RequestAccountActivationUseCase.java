package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import java.util.UUID;

public interface RequestAccountActivationUseCase {

    void requestActivation(UUID userId, String email, String fullName);
}
