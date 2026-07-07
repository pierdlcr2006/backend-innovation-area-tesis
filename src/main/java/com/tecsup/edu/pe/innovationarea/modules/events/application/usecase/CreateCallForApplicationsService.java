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
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.CallLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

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
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        CallStatus status = EventUseCaseSupport.parseInitialStatus(command.status(), CallStatus.class, CallStatus.DRAFT);
        CallForApplications call = CallForApplications.create(command.editionId(), command.title(), command.description(),
                command.startDate(), command.endDate(), status, command.rules(), command.requirements(),
                command.maxTeamSize(), command.actorId(), clock.instant());
        CallLifecyclePolicy.validateCreation(call, edition, LocalDate.now(clock));
        if (callRepository.existsOverlappingByEditionIdExcludingId(call.editionId(), null, call.startDate(), call.endDate())) {
            throw new BusinessException("EVENT_CALL_DATE_OVERLAP",
                    "Call dates overlap with another call in the same event edition");
        }
        return EventApplicationMapper.toResult(callRepository.save(call));
    }
}
