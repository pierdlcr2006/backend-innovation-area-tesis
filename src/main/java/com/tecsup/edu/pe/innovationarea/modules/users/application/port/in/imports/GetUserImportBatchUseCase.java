package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;

import java.util.UUID;

public interface GetUserImportBatchUseCase {

    UserImportBatchResult getById(UUID batchId);
}
