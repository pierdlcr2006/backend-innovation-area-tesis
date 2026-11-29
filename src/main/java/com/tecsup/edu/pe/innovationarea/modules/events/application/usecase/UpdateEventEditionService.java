package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateEventEditionCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateEventEditionUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateEventEditionService implements UpdateEventEditionUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final EventEditionRepositoryPort editionRepository;
    private final Clock clock;

    public UpdateEventEditionService(InnovationEventRepositoryPort eventRepository,
                                     EventEditionRepositoryPort editionRepository,
                                     Clock clock) {
        this.eventRepository = eventRepository;
        this.editionRepository = editionRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public EventEditionResult update(UpdateEventEditionCommand command) {
        eventRepository.findById(command.eventId()).orElseThrow(() -> new InnovationEventNotFoundException(command.eventId()));
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        if (!edition.eventId().equals(command.eventId())) {
            throw new BusinessException("EVENT_EDITION_MISMATCH", "Event edition does not belong to the provided event");
        }
        EventPeriod period = EventUseCaseSupport.parseEnum(command.period(), EventPeriod.class);
        if (editionRepository.existsByEventIdAndYearAndPeriodAndIdNot(command.eventId(), command.year(), period, command.editionId())) {
            throw new EventEditionAlreadyExistsException(command.year(), period);
        }
        EventEdition updated = edition.updateDetails(command.name(), command.year(), period, command.startDate(),
                command.endDate(), command.actorId(), clock.instant());
        return EventApplicationMapper.toResult(editionRepository.save(updated));
    }
}
