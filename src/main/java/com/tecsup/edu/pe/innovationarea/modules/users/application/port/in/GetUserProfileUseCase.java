package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;

import java.util.UUID;

public interface GetUserProfileUseCase {

    UserProfileResult getProfile(UUID userId);
}
