package com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.Role;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.mapper.RolePersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.infrastructure.persistence.repository.SpringDataRoleRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RolePersistenceAdapter implements RoleRepositoryPort {

    private final SpringDataRoleRepository roleRepository;

    public RolePersistenceAdapter(SpringDataRoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public Optional<Role> findByCode(RoleCode code) {
        return roleRepository.findByCode(code.value()).map(RolePersistenceMapper::toDomain);
    }
}
