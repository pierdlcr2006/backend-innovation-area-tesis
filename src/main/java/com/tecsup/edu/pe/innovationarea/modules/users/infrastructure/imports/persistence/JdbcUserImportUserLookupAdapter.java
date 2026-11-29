package com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.imports.persistence;

import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportUserLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.users.infrastructure.persistence.repository.SpringDataUserManagementUserRepository;
import org.springframework.stereotype.Component;

@Component
public class JdbcUserImportUserLookupAdapter implements UserImportUserLookupPort {

    private final SpringDataUserManagementUserRepository userRepository;

    public JdbcUserImportUserLookupAdapter(SpringDataUserManagementUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByDni(String dni) {
        return userRepository.existsByDni(dni);
    }
}
