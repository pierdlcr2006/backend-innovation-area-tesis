package com.tecsup.edu.pe.innovationarea.modules.users.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.exception.InvalidUserStatusException;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.UserStatus;

public class UserStatusPolicy {

    public void ensureTransitionAllowed(UserStatus currentStatus, UserStatus nextStatus) {
        if (currentStatus == UserStatus.DISABLED && nextStatus == UserStatus.PENDING) {
            throw new InvalidUserStatusException("Cannot move a disabled user back to pending");
        }
    }
}
