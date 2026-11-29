package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.RemoveRoleCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.RemoveRoleFromUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.RoleLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRoleRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.RoleNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RemoveRoleFromUserService implements RemoveRoleFromUserUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleLookupPort roleLookup;
    private final UserRoleRepositoryPort userRoleRepository;
    private final UserAuditPort userAudit;

    public RemoveRoleFromUserService(UserRepositoryPort userRepository, RoleLookupPort roleLookup, UserRoleRepositoryPort userRoleRepository, UserAuditPort userAudit) {
        this.userRepository = userRepository;
        this.roleLookup = roleLookup;
        this.userRoleRepository = userRoleRepository;
        this.userAudit = userAudit;
    }

    @Override
    @Transactional
    public UserResult removeRole(RemoveRoleCommand command) {
        var user = userRepository.findById(command.userId()).orElseThrow(UserNotFoundException::new);
        String roleCode = command.roleCode().trim().toUpperCase();
        if (!roleLookup.existsByCode(roleCode)) {
            throw new RoleNotFoundException(roleCode);
        }
        user.ensureCanRemoveRole(roleCode);
        userRoleRepository.removeRole(command.userId(), roleCode);
        userAudit.recordRoleRemoved(command.userId(), roleCode, command.actorId());
        return userRepository.findById(command.userId())
                .map(UserApplicationMapper::toResult)
                .orElseThrow(UserNotFoundException::new);
    }
}
