package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateInnovationEventUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateInnovationEventService implements CreateInnovationEventUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final Clock clock;

    public CreateInnovationEventService(InnovationEventRepositoryPort eventRepository, Clock clock) {
        this.eventRepository = eventRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public InnovationEventResult create(CreateInnovationEventCommand command) {
        InnovationEventType type = EventUseCaseSupport.parseEnum(command.type(), InnovationEventType.class);
        if (eventRepository.findByType(type).isPresent()) {
            throw new InnovationEventAlreadyExistsException(type);
        }
        InnovationEvent event = InnovationEvent.create(type, command.name(), command.description(), command.actorId(), clock.instant());
        return EventApplicationMapper.toResult(eventRepository.save(event));
    }
}
