package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import java.util.UUID;

public interface UserRoleRepositoryPort {

    void assignRole(UUID userId, String roleCode);

    void removeRole(UUID userId, String roleCode);
}
