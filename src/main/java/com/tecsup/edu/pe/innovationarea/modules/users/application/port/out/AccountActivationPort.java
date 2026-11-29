package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;

import java.util.UUID;

public interface AccountActivationPort {

    void sendActivation(UUID userId, Email email, String fullName);
}
