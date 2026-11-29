package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.ChangeUserStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.ChangeUserStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserSessionRevocationPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ChangeUserStatusService implements ChangeUserStatusUseCase {

    private final UserRepositoryPort userRepository;
    private final UserAuditPort userAudit;
    private final UserSessionRevocationPort sessionRevocation;
    private final Clock clock;

    public ChangeUserStatusService(UserRepositoryPort userRepository, UserAuditPort userAudit, UserSessionRevocationPort sessionRevocation, Clock clock) {
        this.userRepository = userRepository;
        this.userAudit = userAudit;
        this.sessionRevocation = sessionRevocation;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserResult changeStatus(ChangeUserStatusCommand command) {
        var user = userRepository.findById(command.userId()).orElseThrow(UserNotFoundException::new);
        var nextStatus = CreateUserService.parseEnum(command.status(), UserStatus.class, user.status());
        var saved = userRepository.save(user.changeStatus(nextStatus, clock.instant()));
        if (saved.status() != UserStatus.ACTIVE) {
            sessionRevocation.revokeActiveSessions(saved.id().value());
        }
        userAudit.recordStatusChanged(saved.id().value(), saved.status().name(), command.actorId());
        return UserApplicationMapper.toResult(saved);
    }
}
