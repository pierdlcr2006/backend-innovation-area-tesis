package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(description = "Fila validada o procesada dentro de una importacion masiva de usuarios.")
public record UserImportRowResponse(
        UUID id,
        UUID batchId,
        int rowNumber,
        @Schema(allowableValues = {"VALID", "INVALID", "CREATED", "FAILED", "SKIPPED"})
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
        @Schema(allowableValues = {"STUDENT", "TEACHER", "ADMIN", "STAFF", "COORDINATOR"})
        String userType,
        @Schema(allowableValues = {"ACTIVE", "INACTIVE", "DISABLED"})
        String requestedStatus,
        @Schema(allowableValues = {"GOOGLE", "LOCAL"})
        String resolvedProvider,
        @Schema(allowableValues = {"ACTIVE", "INACTIVE", "DISABLED", "PENDING"})
        String resolvedStatus,
        List<UserImportErrorResponse> errors,
        UUID createdUserId,
        Instant processedAt,
        Instant createdAt
) {
}
