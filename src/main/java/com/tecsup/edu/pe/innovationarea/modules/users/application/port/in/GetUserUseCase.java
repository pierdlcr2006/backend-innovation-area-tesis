package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;

import java.util.UUID;

public interface GetUserUseCase {

    UserResult getById(UUID userId);
}
