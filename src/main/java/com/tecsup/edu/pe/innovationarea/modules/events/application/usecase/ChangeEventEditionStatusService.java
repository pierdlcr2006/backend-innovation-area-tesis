package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeEventEditionStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.EventEditionResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeEventEditionStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEditionStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.EventEditionLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class ChangeEventEditionStatusService implements ChangeEventEditionStatusUseCase {

    private final InnovationEventRepositoryPort eventRepository;
    private final EventEditionRepositoryPort editionRepository;
    private final Clock clock;

    public ChangeEventEditionStatusService(InnovationEventRepositoryPort eventRepository,
                                           EventEditionRepositoryPort editionRepository,
                                           Clock clock) {
        this.eventRepository = eventRepository;
        this.editionRepository = editionRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public EventEditionResult change(ChangeEventEditionStatusCommand command) {
        eventRepository.findById(command.eventId()).orElseThrow(() -> new InnovationEventNotFoundException(command.eventId()));
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        if (!edition.eventId().equals(command.eventId())) {
            throw new BusinessException("EVENT_EDITION_MISMATCH", "Event edition does not belong to the provided event");
        }
        EventEditionStatus nextStatus = EventUseCaseSupport.parseEnum(command.status(), EventEditionStatus.class);
        EventEditionLifecyclePolicy.validateTransition(edition.status(), nextStatus);
        return EventApplicationMapper.toResult(editionRepository.save(edition.changeStatus(nextStatus, command.actorId(), clock.instant())));
    }
}
