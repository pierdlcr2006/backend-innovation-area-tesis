package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleSummaryResult;

import java.util.List;

public interface ListRolesUseCase {
    List<RoleSummaryResult> listActiveRoles();
}
