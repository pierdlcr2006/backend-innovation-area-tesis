package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.PermissionCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.RoleJpaEntity;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataPermissionRepository;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataRoleRepository;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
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
    public boolean existsByCode(RoleCode code) {
        return roleRepository.existsByCode(code.value());
    }

    @Override
    public boolean hasActiveUsersDependingOnlyOnRole(RoleCode roleCode) {
        return roleRepository.existsActiveUserDependingOnlyOnRole(roleCode.value());
    }

    @Override
    public Set<UUID> findActiveUserIdsByRole(RoleCode roleCode) {
        return roleRepository.findActiveUserIdsByRole(roleCode.value());
    }

    @Override
    public Role save(Role role, Set<PermissionCode> permissionCodes) {
        RoleJpaEntity entity = RoleJpaEntity.create(
                role.id(),
                role.code().value(),
                role.name(),
                role.description(),
                role.active()
        );
        entity.setPermissions(findPermissionEntities(permissionCodes));
        return RolePersistenceMapper.toDomain(roleRepository.save(entity));
    }

    @Override
    public Role updateDetails(RoleCode roleCode, String name, String description) {
        var role = roleRepository.findByCode(roleCode.value())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        role.setName(name);
        role.setDescription(description);
        return RolePersistenceMapper.toDomain(roleRepository.save(role));
    }

    @Override
    public Role changeStatus(RoleCode roleCode, boolean active) {
        var role = roleRepository.findByCode(roleCode.value())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        role.setActive(active);
        return RolePersistenceMapper.toDomain(roleRepository.save(role));
    }

    @Override
    public Role replacePermissions(RoleCode roleCode, Set<PermissionCode> permissionCodes) {
        var role = roleRepository.findByCode(roleCode.value())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        role.setPermissions(findPermissionEntities(permissionCodes));
        return RolePersistenceMapper.toDomain(roleRepository.save(role));
    }

    private Set<com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.entity.PermissionJpaEntity> findPermissionEntities(Set<PermissionCode> permissionCodes) {
        Set<String> codes = permissionCodes.stream()
                .map(PermissionCode::value)
                .collect(Collectors.toSet());
        return permissionRepository.findByActiveTrueAndCodeIn(codes).stream()
                .collect(Collectors.toSet());
    }
}
