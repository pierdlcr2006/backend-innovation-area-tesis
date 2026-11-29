package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListEventEditionsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListEventEditionsService implements ListEventEditionsUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final EventEditionRepositoryPort editionRepository;

    public ListEventEditionsService(InnovationEventRepositoryPort eventRepository, EventEditionRepositoryPort editionRepository) {
        this.eventRepository = eventRepository;
        this.editionRepository = editionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventEditionResult> listByEvent(UUID eventId) {
        eventRepository.findById(eventId).orElseThrow(() -> new InnovationEventNotFoundException(eventId));
        return editionRepository.findAllByEventId(eventId).stream()
                .map(EventApplicationMapper::toResult)
                .toList();
    }
}
