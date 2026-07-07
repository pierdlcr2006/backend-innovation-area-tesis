package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.mapper.EventPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository.SpringDataCallForApplicationsRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class CallForApplicationsPersistenceAdapter implements CallForApplicationsRepositoryPort {

    private final SpringDataCallForApplicationsRepository callRepository;

    public CallForApplicationsPersistenceAdapter(SpringDataCallForApplicationsRepository callRepository) {
        this.callRepository = callRepository;
    }

    @Override
    public Optional<CallForApplications> findById(UUID id) {
        return callRepository.findById(id).map(EventPersistenceMapper::toDomain);
    }

    @Override
    public List<CallForApplications> findAllByEditionId(UUID editionId) {
        return callRepository.findAllByEditionIdOrderByStartDateDesc(editionId).stream()
                .map(EventPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsOpenByEditionId(UUID editionId) {
        return callRepository.existsByEditionIdAndStatus(editionId, "OPEN");
    }

    @Override
    public boolean existsOverlappingByEditionIdExcludingId(UUID editionId, UUID excludedCallId, LocalDate startDate, LocalDate endDate) {
        return callRepository.existsOverlappingByEditionIdExcludingId(editionId, excludedCallId, startDate, endDate);
    }

    @Override
    public CallForApplications save(CallForApplications call) {
        return EventPersistenceMapper.toDomain(callRepository.save(EventPersistenceMapper.toEntity(call)));
    }
}
