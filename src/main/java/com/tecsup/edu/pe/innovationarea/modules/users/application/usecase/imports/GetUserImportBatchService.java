package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserImportApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.GetUserImportBatchUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetUserImportBatchService implements GetUserImportBatchUseCase {

    private final UserImportBatchRepositoryPort repository;

    public GetUserImportBatchService(UserImportBatchRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserImportBatchResult getById(UUID batchId) {
        return repository.findBatchById(batchId)
                .map(UserImportApplicationMapper::toResult)
                .orElseThrow(() -> new ResourceNotFoundException("USER_IMPORT_NOT_FOUND", "Importacion no encontrada"));
    }
}
