package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.CurrentUserResult;

import java.util.UUID;

public interface GetCurrentUserUseCase {

    CurrentUserResult getCurrentUser(UUID userId);
}
