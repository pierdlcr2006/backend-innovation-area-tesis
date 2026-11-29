package com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.UUID;

public class ProjectMemberAlreadyExistsException extends BusinessException {

    public ProjectMemberAlreadyExistsException(UUID userId) {
        super("PROJECT_MEMBER_ALREADY_EXISTS", "User is already an active project member: " + userId);
    }
}
