package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;

public interface UpdateUserProfileUseCase {

    UserProfileResult updateProfile(UpdateUserCommand command);
}
