package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserProfileResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserProfileUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetUserProfileService implements GetUserProfileUseCase {

    private final UserRepositoryPort userRepository;

    public GetUserProfileService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResult getProfile(UUID userId) {
        return userRepository.findById(userId)
                .map(UserApplicationMapper::toProfile)
                .orElseThrow(UserNotFoundException::new);
    }
}
