package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserImportBatchRepositoryPort {

    UserImportBatch saveBatch(UserImportBatch batch);

    void saveRows(List<UserImportRow> rows);

    Optional<UserImportBatch> findBatchById(UUID batchId);

    PagedResult<UserImportRow> findRows(UUID batchId, int page, int size);

    List<UserImportRow> findRowsByStatus(UUID batchId, UserImportRowStatus status);

    UserImportBatch markProcessing(UUID batchId, UUID actorId, Instant now);

    void markRowCreated(UUID rowId, UUID createdUserId, Instant now);

    void markRowFailed(UUID rowId, String errorMessage, Instant now);

    UserImportBatch finishBatch(UUID batchId, UserImportBatchStatus status, int createdRows, int failedRows, String errorMessage, Instant now);
}
