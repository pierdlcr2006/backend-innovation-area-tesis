package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.valueobject.Email;

public interface InstitutionalEmailPolicyPort {

    boolean isInstitutional(Email email);
}
