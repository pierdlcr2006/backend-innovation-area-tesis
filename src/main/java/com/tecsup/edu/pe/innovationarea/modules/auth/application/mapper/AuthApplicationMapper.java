package com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.CurrentUserResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.User;

public final class AuthApplicationMapper {

    private AuthApplicationMapper() {
    }

    public static CurrentUserResult toCurrentUserResult(User user) {
        return new CurrentUserResult(
                user.id().value().toString(),
                user.email().value(),
                user.fullName(),
                user.roleCodes(),
                user.permissionCodes()
        );
    }
}
