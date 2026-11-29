package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports;

public interface UserImportUserLookupPort {

    boolean existsByEmail(String email);

    boolean existsByDni(String dni);
}
