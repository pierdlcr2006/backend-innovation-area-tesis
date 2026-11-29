package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.mapper.EventPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository.SpringDataEventEditionRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class EventEditionPersistenceAdapter implements EventEditionRepositoryPort {

    private final SpringDataEventEditionRepository editionRepository;

    public EventEditionPersistenceAdapter(SpringDataEventEditionRepository editionRepository) {
        this.editionRepository = editionRepository;
    }

    @Override
    public Optional<EventEdition> findById(UUID id) {
        return editionRepository.findById(id).map(EventPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEventIdAndYearAndPeriod(UUID eventId, int year, EventPeriod period) {
        return editionRepository.existsByEventIdAndYearAndPeriod(eventId, year, period.name());
    }

    @Override
    public boolean existsByEventIdAndYearAndPeriodAndIdNot(UUID eventId, int year, EventPeriod period, UUID editionId) {
        return editionRepository.existsByEventIdAndYearAndPeriodAndIdNot(eventId, year, period.name(), editionId);
    }

    @Override
    public List<EventEdition> findAllByEventId(UUID eventId) {
        return editionRepository.findAllByEventIdOrderByYearDescStartDateDesc(eventId).stream()
                .map(EventPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public EventEdition save(EventEdition edition) {
        return EventPersistenceMapper.toDomain(editionRepository.save(EventPersistenceMapper.toEntity(edition)));
    }
}
