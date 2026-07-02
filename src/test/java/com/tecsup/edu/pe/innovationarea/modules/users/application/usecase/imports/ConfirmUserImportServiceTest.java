package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ConfirmUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportAsyncProcessorPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatch;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRow;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class ConfirmUserImportServiceTest {

    @Test
    void confirmMarksBatchProcessingAndTriggersAsyncProcessor() {
        UUID batchId = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        AtomicReference<UUID> processedBatch = new AtomicReference<>();
        var repository = new StubRepository(batchId);
        UserImportAsyncProcessorPort processor = processedBatch::set;
        var service = new ConfirmUserImportService(
                repository,
                processor,
                Clock.fixed(Instant.parse("2026-07-01T20:00:00Z"), ZoneOffset.UTC)
        );

        var result = service.confirm(new ConfirmUserImportCommand(batchId, actorId));

        assertThat(result.status()).isEqualTo("PROCESSING");
        assertThat(result.confirmedBy()).isEqualTo(actorId);
        assertThat(processedBatch.get()).isEqualTo(batchId);
    }

    private static class StubRepository implements UserImportBatchRepositoryPort {
        private UserImportBatch batch;

        StubRepository(UUID batchId) {
            this.batch = new UserImportBatch(batchId, "usuarios.xlsx", UserImportBatchStatus.VALIDATED, 1, 1, 0, 0, 0, null, UUID.randomUUID(), null, Instant.parse("2026-07-01T19:00:00Z"), null, null, null);
        }

        @Override
        public UserImportBatch saveBatch(UserImportBatch batch) {
            this.batch = batch;
            return batch;
        }

        @Override
        public void saveRows(List<UserImportRow> rows) {
        }

        @Override
        public Optional<UserImportBatch> findBatchById(UUID batchId) {
            return Optional.of(batch);
        }

        @Override
        public PagedResult<UserImportRow> findRows(UUID batchId, int page, int size) {
            return new PagedResult<>(List.of(), 0, size, 0, 0, true, true);
        }

        @Override
        public List<UserImportRow> findRowsByStatus(UUID batchId, UserImportRowStatus status) {
            return List.of();
        }

        @Override
        public UserImportBatch markProcessing(UUID batchId, UUID actorId, Instant now) {
            batch = new UserImportBatch(batch.id(), batch.originalFileName(), UserImportBatchStatus.PROCESSING, batch.totalRows(), batch.validRows(), batch.invalidRows(), batch.createdRows(), batch.failedRows(), batch.errorMessage(), batch.createdBy(), actorId, batch.createdAt(), now, now, null);
            return batch;
        }

        @Override
        public void markRowCreated(UUID rowId, UUID createdUserId, Instant now) {
        }

        @Override
        public void markRowFailed(UUID rowId, String errorMessage, Instant now) {
        }

        @Override
        public UserImportBatch finishBatch(UUID batchId, UserImportBatchStatus status, int createdRows, int failedRows, String errorMessage, Instant now) {
            return batch;
        }
    }
}
