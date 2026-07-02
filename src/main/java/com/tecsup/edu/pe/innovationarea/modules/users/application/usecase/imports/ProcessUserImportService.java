package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.CreateUserCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.CreateUserUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportRowStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

@Service
public class ProcessUserImportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessUserImportService.class);

    private final UserImportBatchRepositoryPort repository;
    private final CreateUserUseCase createUserUseCase;
    private final Clock clock;

    public ProcessUserImportService(UserImportBatchRepositoryPort repository, CreateUserUseCase createUserUseCase, Clock clock) {
        this.repository = repository;
        this.createUserUseCase = createUserUseCase;
        this.clock = clock;
    }

    public void process(UUID batchId) {
        int createdRows = 0;
        int failedRows = 0;
        try {
            var batch = repository.findBatchById(batchId).orElseThrow();
            var rows = repository.findRowsByStatus(batchId, UserImportRowStatus.VALID);
            UUID actorId = batch.confirmedBy() != null ? batch.confirmedBy() : batch.createdBy();
            for (var row : rows) {
                try {
                    var data = row.data();
                    var result = createUserUseCase.create(new CreateUserCommand(
                            data.firstName(),
                            data.lastName(),
                            data.institutionalEmail(),
                            data.personalEmail(),
                            data.dni(),
                            data.phone(),
                            null,
                            data.campusCode(),
                            data.careerCode(),
                            data.areaCode(),
                            data.userType(),
                            data.requestedStatus(),
                            null,
                            actorId
                    ));
                    repository.markRowCreated(row.id(), UUID.fromString(result.id()), clock.instant());
                    createdRows++;
                } catch (RuntimeException exception) {
                    failedRows++;
                    repository.markRowFailed(row.id(), safeMessage(exception), clock.instant());
                }
            }
            UserImportBatchStatus status = failedRows == 0 ? UserImportBatchStatus.COMPLETED : UserImportBatchStatus.COMPLETED_WITH_ERRORS;
            repository.finishBatch(batchId, status, createdRows, failedRows, null, clock.instant());
        } catch (RuntimeException exception) {
            LOGGER.error("User import batch {} failed", batchId, exception);
            repository.finishBatch(batchId, UserImportBatchStatus.FAILED, createdRows, failedRows, safeMessage(exception), clock.instant());
        }
    }

    private String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }
        return message.length() > 1000 ? message.substring(0, 1000) : message;
    }
}
