package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.command.ChangeRoleStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.RoleResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AccessApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ChangeRoleStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.AccessAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.RoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.RoleUpdateNotAllowedException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.RoleCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeRoleStatusService implements ChangeRoleStatusUseCase {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final RoleRepositoryPort roleRepository;
    private final AccessAuditPort accessAudit;
    private final RoleSessionRevocationService roleSessionRevocationService;

    public ChangeRoleStatusService(RoleRepositoryPort roleRepository, AccessAuditPort accessAudit, RoleSessionRevocationService roleSessionRevocationService) {
        this.roleRepository = roleRepository;
        this.accessAudit = accessAudit;
        this.roleSessionRevocationService = roleSessionRevocationService;
    }

    @Override
    @Transactional
    public RoleResult changeStatus(ChangeRoleStatusCommand command) {
        RoleCode roleCode = new RoleCode(command.roleCode());
        roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new RoleNotFoundException(roleCode.value()));
        if (!command.active()) {
            validateDeactivation(roleCode);
        }

        var updated = roleRepository.changeStatus(roleCode, command.active());
        accessAudit.recordRoleStatusChanged(roleCode.value(), command.active(), command.actorId());
        if (!command.active()) {
            roleSessionRevocationService.revokeActiveSessionsByRole(roleCode);
        }
        return AccessApplicationMapper.toResult(updated);
    }

    private void validateDeactivation(RoleCode roleCode) {
        if (SUPER_ADMIN.equals(roleCode.value())) {
            throw new RoleUpdateNotAllowedException("SUPER_ADMIN cannot be deactivated");
        }
        if (roleRepository.hasActiveUsersDependingOnlyOnRole(roleCode)) {
            throw new RoleUpdateNotAllowedException("Role cannot be deactivated because it is the only active role for one or more active users");
        }
    }
}
