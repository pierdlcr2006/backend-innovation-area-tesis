package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;

public interface GetRoleUseCase {
    RoleResult getByCode(String roleCode);
}
