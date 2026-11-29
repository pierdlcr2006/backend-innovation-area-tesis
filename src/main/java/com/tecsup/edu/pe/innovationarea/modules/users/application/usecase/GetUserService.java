package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.UserResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.GetUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.UserRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetUserService implements GetUserUseCase {

    private final UserRepositoryPort userRepository;

    public GetUserService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResult getById(UUID userId) {
        return userRepository.findById(userId)
                .map(UserApplicationMapper::toResult)
                .orElseThrow(UserNotFoundException::new);
    }
}
