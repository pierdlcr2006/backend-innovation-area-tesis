package com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserImportRowResult(
        UUID id,
        UUID batchId,
        int rowNumber,
        String status,
        String firstName,
        String lastName,
        String institutionalEmail,
        String personalEmail,
        String dni,
        String phone,
        String campusCode,
        String careerCode,
        String areaCode,
        String userType,
        String requestedStatus,
        String resolvedProvider,
        String resolvedStatus,
        List<UserImportErrorResult> errors,
        UUID createdUserId,
        Instant processedAt,
        Instant createdAt
) {
}
