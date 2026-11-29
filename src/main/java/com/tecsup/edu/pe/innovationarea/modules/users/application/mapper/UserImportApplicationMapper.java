package com.tecsup.edu.pe.innovationarea.modules.users.application.mapper;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportErrorResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportRowResult;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportError;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;

public final class UserImportApplicationMapper {

    private UserImportApplicationMapper() {
    }

    public static UserImportBatchResult toResult(UserImportBatch batch) {
        return new UserImportBatchResult(
                batch.id(),
                batch.originalFileName(),
                batch.status().name(),
                batch.totalRows(),
                batch.validRows(),
                batch.invalidRows(),
                batch.createdRows(),
                batch.failedRows(),
                batch.errorMessage(),
                batch.createdBy(),
                batch.confirmedBy(),
                batch.createdAt(),
                batch.confirmedAt(),
                batch.startedAt(),
                batch.finishedAt()
        );
    }

    public static UserImportRowResult toResult(UserImportRow row) {
        var data = row.data();
        return new UserImportRowResult(
                row.id(),
                row.batchId(),
                row.rowNumber(),
                row.status().name(),
                data.firstName(),
                data.lastName(),
                data.institutionalEmail(),
                data.personalEmail(),
                data.dni(),
                data.phone(),
                data.campusCode(),
                data.careerCode(),
                data.areaCode(),
                data.userType(),
                data.requestedStatus(),
                row.resolvedProvider(),
                row.resolvedStatus(),
                row.errors().stream().map(UserImportApplicationMapper::toResult).toList(),
                row.createdUserId(),
                row.processedAt(),
                row.createdAt()
        );
    }

    public static PagedResult<UserImportRowResult> toResult(PagedResult<UserImportRow> rows) {
        return new PagedResult<>(
                rows.content().stream().map(UserImportApplicationMapper::toResult).toList(),
                rows.page(),
                rows.size(),
                rows.totalElements(),
                rows.totalPages(),
                rows.first(),
                rows.last()
        );
    }

    private static UserImportErrorResult toResult(UserImportError error) {
        return new UserImportErrorResult(error.field(), error.message());
    }
}
