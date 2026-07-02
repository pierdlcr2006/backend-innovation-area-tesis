package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.CreateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.CreateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.AccountActivationPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.CampusLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.InstitutionalEmailPolicyPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserAuditPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.AuthProvider;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserType;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.AreaCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CampusCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.CareerCode;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Dni;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.PhoneNumber;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.UserId;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class CreateUserService implements CreateUserUseCase {

    private final UserRepositoryPort userRepository;
    private final UserAuditPort userAudit;
    private final CampusLookupPort campusLookup;
    private final InstitutionalEmailPolicyPort institutionalEmailPolicy;
    private final AccountActivationPort accountActivation;
    private final Clock clock;

    public CreateUserService(
            UserRepositoryPort userRepository,
            UserAuditPort userAudit,
            CampusLookupPort campusLookup,
            InstitutionalEmailPolicyPort institutionalEmailPolicy,
            AccountActivationPort accountActivation,
            Clock clock
    ) {
        this.userRepository = userRepository;
        this.userAudit = userAudit;
        this.campusLookup = campusLookup;
        this.institutionalEmailPolicy = institutionalEmailPolicy;
        this.accountActivation = accountActivation;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserResult create(CreateUserCommand command) {
        Email institutionalEmail = new Email(command.institutionalEmail());
        if (userRepository.existsByInstitutionalEmail(institutionalEmail)) {
            throw new UserAlreadyExistsException(institutionalEmail.value());
        }
        ensureCampusExists(command.campusCode(), campusLookup);

        Instant now = clock.instant();
        AuthProvider provider = institutionalEmailPolicy.isInstitutional(institutionalEmail) ? AuthProvider.GOOGLE : AuthProvider.LOCAL;
        UserStatus status = provider == AuthProvider.LOCAL
                ? UserStatus.PENDING
                : parseEnum(command.status(), UserStatus.class, UserStatus.ACTIVE);
        User user = User.create(
                UserId.newId(),
                command.firstName(),
                command.lastName(),
                institutionalEmail,
                optionalEmail(command.personalEmail()),
                new Dni(command.dni()),
                new PhoneNumber(command.phone()),
                command.photoUrl(),
                new CampusCode(command.campusCode()),
                new CareerCode(command.careerCode()),
                new AreaCode(command.areaCode()),
                parseEnum(command.userType(), UserType.class, UserType.STAFF),
                status,
                provider,
                now
        );

        User saved = userRepository.save(user);
        userAudit.recordUserCreated(saved.id().value(), command.actorId());
        if (saved.provider() == AuthProvider.LOCAL && saved.status() == UserStatus.PENDING) {
            accountActivation.sendActivation(saved.id().value(), saved.institutionalEmail(), saved.fullName());
        }
        return UserApplicationMapper.toResult(saved);
    }

    static Email optionalEmail(String value) {
        return value == null || value.isBlank() ? null : new Email(value);
    }

    static <T extends Enum<T>> T parseEnum(String value, Class<T> type, T defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Enum.valueOf(type, value.trim().toUpperCase());
    }

    static void ensureCampusExists(String campusCode, CampusLookupPort campusLookup) {
        if (campusCode != null && !campusCode.isBlank() && !campusLookup.existsByCode(campusCode)) {
            throw new BusinessException("USER_INVALID_CAMPUS", "Campus code is not valid");
        }
    }
}
