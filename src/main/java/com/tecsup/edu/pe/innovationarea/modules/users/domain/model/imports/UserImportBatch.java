package com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports;

import java.time.Instant;
import java.util.UUID;

public record UserImportBatch(
        UUID id,
        String originalFileName,
        UserImportBatchStatus status,
        int totalRows,
        int validRows,
        int invalidRows,
        int createdRows,
        int failedRows,
        String errorMessage,
        UUID createdBy,
        UUID confirmedBy,
        Instant createdAt,
        Instant confirmedAt,
        Instant startedAt,
        Instant finishedAt
) {
}
