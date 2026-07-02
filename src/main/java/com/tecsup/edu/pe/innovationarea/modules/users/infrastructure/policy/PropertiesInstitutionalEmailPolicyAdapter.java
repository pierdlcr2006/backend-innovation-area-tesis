package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.policy;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.config.AuthApplicationProperties;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.InstitutionalEmailPolicyPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;
import org.springframework.stereotype.Component;

@Component
public class PropertiesInstitutionalEmailPolicyAdapter implements InstitutionalEmailPolicyPort {

    private final AuthApplicationProperties authProperties;

    public PropertiesInstitutionalEmailPolicyAdapter(AuthApplicationProperties authProperties) {
        this.authProperties = authProperties;
    }

    @Override
    public boolean isInstitutional(Email email) {
        return authProperties.allowedEmailDomains().stream().anyMatch(email::belongsToDomain);
    }
}
