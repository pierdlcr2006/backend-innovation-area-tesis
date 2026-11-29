package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.RoleLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.repository.SpringDataUserManagementRoleRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RoleLookupPersistenceAdapter implements RoleLookupPort {

    private final SpringDataUserManagementRoleRepository roleRepository;

    public RoleLookupPersistenceAdapter(SpringDataUserManagementRoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Optional<RoleSummaryResult> findByCode(String roleCode) {
        return roleRepository.findByCode(roleCode.trim().toUpperCase())
                .map(role -> new RoleSummaryResult(
                        role.getCode(),
                        role.getName(),
                        role.getPermissions().stream()
                                .filter(permission -> permission.isActive())
                                .map(permission -> permission.getCode())
                                .collect(Collectors.toSet())
                ));
    }

    @Override
    public boolean existsByCode(String roleCode) {
        return roleRepository.existsByCode(roleCode.trim().toUpperCase());
    }
}
