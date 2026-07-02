package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ConfirmUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserImportApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.ConfirmUserImportUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportAsyncProcessorPort;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.users.domain.model.imports.UserImportBatchStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ConfirmUserImportService implements ConfirmUserImportUseCase {

    private final UserImportBatchRepositoryPort repository;
    private final UserImportAsyncProcessorPort asyncProcessor;
    private final Clock clock;

    public ConfirmUserImportService(UserImportBatchRepositoryPort repository, UserImportAsyncProcessorPort asyncProcessor, Clock clock) {
        this.repository = repository;
        this.asyncProcessor = asyncProcessor;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UserImportBatchResult confirm(ConfirmUserImportCommand command) {
        var batch = repository.findBatchById(command.batchId())
                .orElseThrow(() -> new ResourceNotFoundException("USER_IMPORT_NOT_FOUND", "Importacion no encontrada"));
        if (batch.status() != UserImportBatchStatus.VALIDATED) {
            throw new BusinessException("USER_IMPORT_INVALID_STATUS", "Solo se puede confirmar una importacion validada");
        }
        if (batch.invalidRows() > 0) {
            throw new BusinessException("USER_IMPORT_HAS_ERRORS", "No se puede confirmar una importacion con filas invalidas");
        }
        if (batch.validRows() == 0) {
            throw new BusinessException("USER_IMPORT_NO_VALID_ROWS", "No hay filas validas para importar");
        }
        var processing = repository.markProcessing(command.batchId(), command.actorId(), clock.instant());
        asyncProcessor.process(command.batchId());
        return UserImportApplicationMapper.toResult(processing);
    }
}
