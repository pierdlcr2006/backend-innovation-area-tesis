package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.PermissionResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListPermissionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PermissionRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListPermissionsService implements ListPermissionsUseCase {

    private final PermissionRepositoryPort permissionRepository;

    public ListPermissionsService(PermissionRepositoryPort permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResult> listActivePermissions() {
        return permissionRepository.findAllActive().stream()
                .map(permission -> new PermissionResult(permission.code().value(), permission.module(), permission.description()))
                .toList();
    }
}
