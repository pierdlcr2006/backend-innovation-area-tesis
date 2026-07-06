package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeCallStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeCallStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.CallForApplicationsNotFoundException;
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
public class ChangeCallStatusService implements ChangeCallStatusUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final CallForApplicationsRepositoryPort callRepository;
    private final Clock clock;

    public ChangeCallStatusService(EventEditionRepositoryPort editionRepository,
                                   CallForApplicationsRepositoryPort callRepository,
                                   Clock clock) {
        this.editionRepository = editionRepository;
        this.callRepository = callRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CallForApplicationsResult change(ChangeCallStatusCommand command) {
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        CallForApplications call = callRepository.findById(command.callId())
                .orElseThrow(() -> new CallForApplicationsNotFoundException(command.callId()));
        if (!call.editionId().equals(command.editionId())) {
            throw new BusinessException("EVENT_CALL_MISMATCH", "Call does not belong to the provided event edition");
        }
        CallStatus nextStatus = EventUseCaseSupport.parseEnum(command.status(), CallStatus.class);
        CallLifecyclePolicy.validateTransition(call, edition, nextStatus, LocalDate.now(clock));
        if (nextStatus == CallStatus.OPEN && callRepository.existsOpenByEditionId(command.editionId())) {
            throw new BusinessException("EVENT_CALL_OPEN_ALREADY_EXISTS",
                    "Event edition already has an open call for applications");
        }
        return EventApplicationMapper.toResult(callRepository.save(call.changeStatus(nextStatus, command.actorId(), clock.instant())));
    }
}
