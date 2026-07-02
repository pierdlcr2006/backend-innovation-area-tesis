package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.auth;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.RequestAccountActivationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.AccountActivationPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthAccountActivationAdapter implements AccountActivationPort {

    private final RequestAccountActivationUseCase requestAccountActivationUseCase;

    public AuthAccountActivationAdapter(RequestAccountActivationUseCase requestAccountActivationUseCase) {
        this.requestAccountActivationUseCase = requestAccountActivationUseCase;
    }

    @Override
    public void sendActivation(UUID userId, Email email, String fullName) {
        requestAccountActivationUseCase.requestActivation(userId, email.value(), fullName);
    }
}
