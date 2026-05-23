package com.tecsup.edu.pe.innovationarea.modules.auth.domain.service;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.exception.UnauthorizedDomainException;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.valueobject.Email;

import java.util.Set;

public class InstitutionalEmailPolicy {

    private final Set<String> allowedDomains;

    public InstitutionalEmailPolicy(Set<String> allowedDomains) {
        this.allowedDomains = allowedDomains;
    }

    public void ensureAllowed(Email email) {
        boolean allowed = allowedDomains.stream().anyMatch(email::belongsToDomain);
        if (!allowed) {
            throw new UnauthorizedDomainException("Only institutional accounts are allowed");
        }
    }
}
