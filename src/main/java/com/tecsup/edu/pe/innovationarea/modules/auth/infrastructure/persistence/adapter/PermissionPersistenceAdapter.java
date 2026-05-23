package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.PermissionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Permission;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.PermissionPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataPermissionRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PermissionPersistenceAdapter implements PermissionRepositoryPort {

    private final SpringDataPermissionRepository permissionRepository;

    public PermissionPersistenceAdapter(SpringDataPermissionRepository permissionRepository) {
        this.permissionRepository = permissionRepository;
    }

    @Override
    public List<Permission> findAllActive() {
        return permissionRepository.findAll().stream()
                .filter(entity -> entity.isActive())
                .map(PermissionPersistenceMapper::toDomain)
                .toList();
    }
}
