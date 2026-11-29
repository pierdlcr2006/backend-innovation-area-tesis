package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Resumen de una importacion masiva de usuarios.")
public record UserImportBatchResponse(
        UUID id,
        String originalFileName,
        @Schema(allowableValues = {"VALIDATED", "PROCESSING", "COMPLETED", "COMPLETED_WITH_ERRORS", "FAILED"})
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
