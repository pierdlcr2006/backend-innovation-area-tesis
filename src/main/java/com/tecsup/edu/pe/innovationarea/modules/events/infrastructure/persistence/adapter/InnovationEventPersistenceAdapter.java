package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.mapper.EventPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository.SpringDataInnovationEventRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class InnovationEventPersistenceAdapter implements InnovationEventRepositoryPort {

    private final SpringDataInnovationEventRepository eventRepository;

    public InnovationEventPersistenceAdapter(SpringDataInnovationEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public Optional<InnovationEvent> findById(UUID id) {
        return eventRepository.findById(id).map(EventPersistenceMapper::toDomain);
    }

    @Override
    public Optional<InnovationEvent> findByType(InnovationEventType type) {
        return eventRepository.findByType(type.name()).map(EventPersistenceMapper::toDomain);
    }

    @Override
    public List<InnovationEvent> findAll() {
        return eventRepository.findAllByOrderByNameAsc().stream()
                .map(EventPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public InnovationEvent save(InnovationEvent event) {
        return EventPersistenceMapper.toDomain(eventRepository.save(EventPersistenceMapper.toEntity(event)));
    }
}
