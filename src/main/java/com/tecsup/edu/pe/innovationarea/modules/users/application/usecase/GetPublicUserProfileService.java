package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PublicUserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetPublicUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.User;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetPublicUserProfileService implements GetPublicUserProfileUseCase {

    private final UserRepositoryPort users;

    public GetPublicUserProfileService(UserRepositoryPort users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public PublicUserProfileResult getProfile(UUID userId) {
        User user = users.findById(userId).filter(candidate -> candidate.status() == UserStatus.ACTIVE)
                .orElseThrow(UserNotFoundException::new);
        return new PublicUserProfileResult(user.id().value(), user.firstName(), user.lastName(), user.fullName(),
                user.photoUrl(), user.campusCode() == null ? null : user.campusCode().value(),
                user.careerCode() == null ? null : user.careerCode().value(),
                user.areaCode() == null ? null : user.areaCode().value(), user.userType().name());
    }
}
