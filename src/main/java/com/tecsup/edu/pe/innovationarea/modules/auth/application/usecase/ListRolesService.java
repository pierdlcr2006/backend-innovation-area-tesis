package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleSummaryResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ListRolesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class ListRolesService implements ListRolesUseCase {

    private final RoleRepositoryPort roleRepository;

    public ListRolesService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleSummaryResult> listActiveRoles() {
        return roleRepository.findAllActive().stream()
                .sorted(Comparator.comparing(role -> role.code().value()))
                .map(AccessApplicationMapper::toSummaryResult)
                .toList();
    }
}
