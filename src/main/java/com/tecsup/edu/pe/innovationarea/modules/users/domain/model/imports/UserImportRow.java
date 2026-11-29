package com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserImportRow(
        UUID id,
        UUID batchId,
        int rowNumber,
        UserImportRowStatus status,
        UserImportRowData data,
        String resolvedProvider,
        String resolvedStatus,
        List<UserImportError> errors,
        UUID createdUserId,
        Instant processedAt,
        Instant createdAt
) {
}
