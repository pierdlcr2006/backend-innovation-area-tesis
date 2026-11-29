package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetRoleService implements GetRoleUseCase {

    private final RoleRepositoryPort roleRepository;

    public GetRoleService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResult getByCode(String roleCode) {
        RoleCode code = new RoleCode(roleCode);
        return roleRepository.findByCode(code)
                .filter(role -> role.active())
                .map(AccessApplicationMapper::toResult)
                .orElseThrow(() -> new RoleNotFoundException(code.value()));
    }
}
