package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListCallsForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListCallsForApplicationsService implements ListCallsForApplicationsUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final CallForApplicationsRepositoryPort callRepository;

    public ListCallsForApplicationsService(EventEditionRepositoryPort editionRepository, CallForApplicationsRepositoryPort callRepository) {
        this.editionRepository = editionRepository;
        this.callRepository = callRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CallForApplicationsResult> listByEdition(UUID editionId) {
        editionRepository.findById(editionId).orElseThrow(() -> new EventEditionNotFoundException(editionId));
        return callRepository.findAllByEditionId(editionId).stream()
                .map(EventApplicationMapper::toResult)
                .toList();
    }
}
