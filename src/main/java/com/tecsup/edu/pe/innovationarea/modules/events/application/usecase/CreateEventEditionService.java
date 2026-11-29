package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateEventEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateEventEditionService implements CreateEventEditionUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final EventEditionRepositoryPort editionRepository;
    private final Clock clock;

    public CreateEventEditionService(InnovationEventRepositoryPort eventRepository, EventEditionRepositoryPort editionRepository, Clock clock) {
        this.eventRepository = eventRepository;
        this.editionRepository = editionRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public EventEditionResult create(CreateEventEditionCommand command) {
        eventRepository.findById(command.eventId()).orElseThrow(() -> new InnovationEventNotFoundException(command.eventId()));
        EventPeriod period = EventUseCaseSupport.parseEnum(command.period(), EventPeriod.class);
        if (editionRepository.existsByEventIdAndYearAndPeriod(command.eventId(), command.year(), period)) {
            throw new EventEditionAlreadyExistsException(command.year(), period);
        }
        EventEditionStatus status = EventUseCaseSupport.parseInitialStatus(command.status(), EventEditionStatus.class, EventEditionStatus.DRAFT);
        EventEdition edition = EventEdition.create(command.eventId(), command.name(), command.year(), period, command.startDate(),
                command.endDate(), status, command.actorId(), clock.instant());
        return EventApplicationMapper.toResult(editionRepository.save(edition));
    }
}
