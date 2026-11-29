package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateInnovationEventCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.InnovationEventResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateInnovationEventUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateInnovationEventService implements UpdateInnovationEventUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final Clock clock;

    public UpdateInnovationEventService(InnovationEventRepositoryPort eventRepository, Clock clock) {
        this.eventRepository = eventRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public InnovationEventResult update(UpdateInnovationEventCommand command) {
        InnovationEvent event = eventRepository.findById(command.eventId())
                .orElseThrow(() -> new InnovationEventNotFoundException(command.eventId()));
        InnovationEvent updated = event.updateDetails(
                command.name(),
                command.description(),
                command.active(),
                command.actorId(),
                clock.instant()
        );
        return EventApplicationMapper.toResult(eventRepository.save(updated));
    }
}
