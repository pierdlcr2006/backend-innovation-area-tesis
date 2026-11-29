package com.tecsup.edu.pe.innovationarea.modules.users.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;

import java.util.Set;

public class UserInstitutionalPolicy {

    private final Set<String> allowedDomains;

    public UserInstitutionalPolicy(Set<String> allowedDomains) {
        this.allowedDomains = allowedDomains;
    }

    public void ensureInstitutionalEmail(Email email) {
        boolean allowed = allowedDomains.stream().anyMatch(email::belongsToDomain);
        if (!allowed) {
            throw new BusinessException("USER_INVALID_INSTITUTIONAL_EMAIL", "User email is not institutional");
        }
    }
}
