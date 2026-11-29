package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateMyProfileCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateUserProfileService implements UpdateUserProfileUseCase {

    private final UserRepositoryPort userRepository;
    private final UserAuditPort userAudit;
    private final Clock clock;

    public UpdateUserProfileService(UserRepositoryPort userRepository, UserAuditPort userAudit, Clock clock) {
        this.userRepository = userRepository;
        this.userAudit = userAudit;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserProfileResult updateProfile(UpdateMyProfileCommand command) {
        var user = userRepository.findById(command.userId()).orElseThrow(UserNotFoundException::new);
        var updated = user.updatePersonalProfile(
                command.firstName(),
                command.lastName(),
                CreateUserService.optionalEmail(command.personalEmail()),
                new PhoneNumber(command.phone()),
                command.photoUrl(),
                clock.instant()
        );
        var saved = userRepository.save(updated);
        userAudit.recordUserUpdated(saved.id().value(), command.userId());
        return UserApplicationMapper.toProfile(saved);
    }
}
