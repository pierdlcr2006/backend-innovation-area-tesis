package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.PermissionResult;

import java.util.List;

public interface ListPermissionsUseCase {

    List<PermissionResult> listActivePermissions();
}
