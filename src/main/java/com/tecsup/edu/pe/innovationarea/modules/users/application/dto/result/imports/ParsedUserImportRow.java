package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowData;

public record ParsedUserImportRow(
        int rowNumber,
        UserImportRowData data
) {
}
