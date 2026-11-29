package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.UpdateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.UpdateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.AreaCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateUserService implements UpdateUserUseCase {

    private final UserRepositoryPort userRepository;
    private final UserAuditPort userAudit;
    private final CampusLookupPort campusLookup;
    private final Clock clock;

    public UpdateUserService(UserRepositoryPort userRepository, UserAuditPort userAudit, CampusLookupPort campusLookup, Clock clock) {
        this.userRepository = userRepository;
        this.userAudit = userAudit;
        this.campusLookup = campusLookup;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserResult update(UpdateUserCommand command) {
        User user = userRepository.findById(command.userId()).orElseThrow(UserNotFoundException::new);
        CreateUserService.ensureCampusExists(command.campusCode(), campusLookup);
        User updated = user.updateProfile(
                command.firstName(),
                command.lastName(),
                CreateUserService.optionalEmail(command.personalEmail()),
                new Dni(command.dni()),
                new PhoneNumber(command.phone()),
                command.photoUrl(),
                new CampusCode(command.campusCode()),
                new CareerCode(command.careerCode()),
                new AreaCode(command.areaCode()),
                CreateUserService.parseEnum(command.userType(), UserType.class, user.userType()),
                clock.instant()
        );
        User saved = userRepository.save(updated);
        userAudit.recordUserUpdated(saved.id().value(), command.actorId());
        return UserApplicationMapper.toResult(saved);
    }
}
