package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.dto.result.CurrentUserResult;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.mapper.AuthApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.GetCurrentUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetCurrentUserService implements GetCurrentUserUseCase {

    private final UserRepositoryPort userRepository;

    public GetCurrentUserService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUserResult getCurrentUser(UUID userId) {
        return userRepository.findById(userId)
                .map(AuthApplicationMapper::toCurrentUserResult)
                .orElseThrow(() -> new ResourceNotFoundException("AUTH_USER_NOT_FOUND", "User was not found"));
    }
}
