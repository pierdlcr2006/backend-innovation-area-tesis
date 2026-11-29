package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports;

import java.time.Instant;
import java.util.UUID;

public record UserImportBatchResult(
        UUID id,
        String originalFileName,
        String status,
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
