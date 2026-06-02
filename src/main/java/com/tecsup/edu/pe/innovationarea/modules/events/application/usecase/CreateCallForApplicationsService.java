package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateCallForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateCallForApplicationsService implements CreateCallForApplicationsUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final CallForApplicationsRepositoryPort callRepository;
    private final Clock clock;

    public CreateCallForApplicationsService(EventEditionRepositoryPort editionRepository, CallForApplicationsRepositoryPort callRepository, Clock clock) {
        this.editionRepository = editionRepository;
        this.callRepository = callRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CallForApplicationsResult create(CreateCallForApplicationsCommand command) {
        editionRepository.findById(command.editionId()).orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        CallStatus status = EventUseCaseSupport.parseEnumOrDefault(command.status(), CallStatus.class, CallStatus.DRAFT);
        CallForApplications call = CallForApplications.create(command.editionId(), command.title(), command.description(),
                command.startDate(), command.endDate(), status, command.rules(), command.requirements(),
                command.maxTeamSize(), command.actorId(), clock.instant());
        return EventApplicationMapper.toResult(callRepository.save(call));
    }
}
