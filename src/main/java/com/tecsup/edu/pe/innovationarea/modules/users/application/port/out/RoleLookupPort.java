package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.RoleSummaryResult;

import java.util.Optional;

public interface RoleLookupPort {

    Optional<RoleSummaryResult> findByCode(String roleCode);

    boolean existsByCode(String roleCode);
}
