package com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.mapper.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportErrorResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportRowResult;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports.UserImportBatchResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports.UserImportErrorResponse;
import com.tecsup.edu.pe.innovationarea.modules.users.presentation.rest.dto.response.imports.UserImportRowResponse;
import com.tecsup.edu.pe.innovationarea.shared.response.PageResponse;

public final class UserImportRestMapper {

    private UserImportRestMapper() {
    }

    public static UserImportBatchResponse toResponse(UserImportBatchResult result) {
        return new UserImportBatchResponse(
                result.id(),
                result.originalFileName(),
                result.status(),
                result.totalRows(),
                result.validRows(),
                result.invalidRows(),
                result.createdRows(),
                result.failedRows(),
                result.errorMessage(),
                result.createdBy(),
                result.confirmedBy(),
                result.createdAt(),
                result.confirmedAt(),
                result.startedAt(),
                result.finishedAt()
        );
    }

    public static PageResponse<UserImportRowResponse> toResponse(PagedResult<UserImportRowResult> result) {
        return new PageResponse<>(
                result.content().stream().map(UserImportRestMapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    private static UserImportRowResponse toResponse(UserImportRowResult result) {
        return new UserImportRowResponse(
                result.id(),
                result.batchId(),
                result.rowNumber(),
                result.status(),
                result.firstName(),
                result.lastName(),
                result.institutionalEmail(),
                result.personalEmail(),
                result.dni(),
                result.phone(),
                result.campusCode(),
                result.careerCode(),
                result.areaCode(),
                result.userType(),
                result.requestedStatus(),
                result.resolvedProvider(),
                result.resolvedStatus(),
                result.errors().stream().map(UserImportRestMapper::toResponse).toList(),
                result.createdUserId(),
                result.processedAt(),
                result.createdAt()
        );
    }

    private static UserImportErrorResponse toResponse(UserImportErrorResult result) {
        return new UserImportErrorResponse(result.field(), result.message());
    }
}
