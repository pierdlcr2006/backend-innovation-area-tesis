package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.DeleteRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.DeleteRoleUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleUpdateNotAllowedException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteRoleService implements DeleteRoleUseCase {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final RoleRepositoryPort roleRepository;
    private final AccessAuditPort accessAudit;
    private final RoleSessionRevocationService roleSessionRevocationService;

    public DeleteRoleService(RoleRepositoryPort roleRepository, AccessAuditPort accessAudit, RoleSessionRevocationService roleSessionRevocationService) {
        this.roleRepository = roleRepository;
        this.accessAudit = accessAudit;
        this.roleSessionRevocationService = roleSessionRevocationService;
    }

    @Override
    @Transactional
    public RoleResult delete(DeleteRoleCommand command) {
        RoleCode roleCode = new RoleCode(command.roleCode());
        roleRepository.findByCode(roleCode)
                .filter(role -> role.active())
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        validateDeletion(roleCode);

        var deleted = roleRepository.changeStatus(roleCode, false);
        accessAudit.recordRoleStatusChanged(roleCode.value(), false, command.actorId());
        roleSessionRevocationService.revokeActiveSessionsByRole(roleCode);
        return AccessApplicationMapper.toResult(deleted);
    }

    private void validateDeletion(RoleCode roleCode) {
        if (SUPER_ADMIN.equals(roleCode.value())) {
            throw new RoleUpdateNotAllowedException("SUPER_ADMIN cannot be deleted");
        }
        if (roleRepository.hasActiveUsersDependingOnlyOnRole(roleCode)) {
            throw new RoleUpdateNotAllowedException("Role cannot be deleted because it is the only active role for one or more active users");
        }
    }
}
