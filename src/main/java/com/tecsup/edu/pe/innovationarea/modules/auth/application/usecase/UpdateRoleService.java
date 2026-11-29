package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.UpdateRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.UpdateRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateRoleService implements UpdateRoleUseCase {

    private final RoleRepositoryPort roleRepository;
    private final AccessAuditPort accessAudit;

    public UpdateRoleService(RoleRepositoryPort roleRepository, AccessAuditPort accessAudit) {
        this.roleRepository = roleRepository;
        this.accessAudit = accessAudit;
    }

    @Override
    @Transactional
    public RoleResult update(UpdateRoleCommand command) {
        RoleCode roleCode = new RoleCode(command.roleCode());
        roleRepository.findByCode(roleCode)
                .filter(role -> role.active())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        var updated = roleRepository.updateDetails(roleCode, command.name(), command.description());
        accessAudit.recordRoleUpdated(roleCode.value(), command.actorId());
        return AccessApplicationMapper.toResult(updated);
    }
}
