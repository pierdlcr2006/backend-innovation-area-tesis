package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.in.ValidatePermissionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.UserRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RbacAuthorizationService implements ValidatePermissionUseCase {

    private final UserRepositoryPort userRepository;

    public RbacAuthorizationService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(UUID userId, String permission) {
        return userRepository.findById(userId)
                .map(user -> user.permissionCodes().contains(permission))
                .orElse(false);
    }
}
