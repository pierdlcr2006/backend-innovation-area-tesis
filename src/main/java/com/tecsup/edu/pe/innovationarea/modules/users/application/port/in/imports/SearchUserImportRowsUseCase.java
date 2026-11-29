package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportRowResult;

import java.util.UUID;

public interface SearchUserImportRowsUseCase {

    PagedResult<UserImportRowResult> search(UUID batchId, int page, int size);
}
