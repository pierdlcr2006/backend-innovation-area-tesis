package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.PagedResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportRowResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.mapper.UserImportApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.SearchUserImportRowsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportBatchRepositoryPort;
import com.tecsup.edu.pe.innovationarea.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SearchUserImportRowsService implements SearchUserImportRowsUseCase {

    private final UserImportBatchRepositoryPort repository;

    public SearchUserImportRowsService(UserImportBatchRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<UserImportRowResult> search(UUID batchId, int page, int size) {
        if (repository.findBatchById(batchId).isEmpty()) {
            throw new ResourceNotFoundException("USER_IMPORT_NOT_FOUND", "Importacion no encontrada");
        }
        return UserImportApplicationMapper.toResult(repository.findRows(batchId, page, size));
    }
}
