package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListInnovationEventsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListInnovationEventsService implements ListInnovationEventsUseCase {

    private final InnovationEventRepositoryPort eventRepository;

    public ListInnovationEventsService(InnovationEventRepositoryPort eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InnovationEventResult> list() {
        return eventRepository.findAll().stream()
                .map(EventApplicationMapper::toResult)
                .toList();
    }
}
