package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataPermissionRepository;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataRoleRepository;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RolePersistenceAdapter implements RoleRepositoryPort {

    private final SpringDataRoleRepository roleRepository;
    private final SpringDataPermissionRepository permissionRepository;

    public RolePersistenceAdapter(SpringDataRoleRepository roleRepository, SpringDataPermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public Optional<Role> findByCode(RoleCode code) {
        return roleRepository.findByCode(code.value()).map(RolePersistenceMapper::toDomain);
    }

    @Override
    public List<Role> findAllActive() {
        return roleRepository.findByActiveTrue().stream()
                .map(RolePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Role replacePermissions(RoleCode roleCode, Set<PermissionCode> permissionCodes) {
        var role = roleRepository.findByCode(roleCode.value())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        Set<String> codes = permissionCodes.stream()
                .map(PermissionCode::value)
                .collect(Collectors.toSet());
        var permissions = permissionRepository.findByActiveTrueAndCodeIn(codes).stream()
                .collect(Collectors.toSet());
        role.setPermissions(permissions);
        return RolePersistenceMapper.toDomain(roleRepository.save(role));
    }
}
