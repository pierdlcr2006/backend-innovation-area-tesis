package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PublicUserProfileResult;

import java.util.UUID;

public interface GetPublicUserProfileUseCase {

    PublicUserProfileResult getProfile(UUID userId);
}
