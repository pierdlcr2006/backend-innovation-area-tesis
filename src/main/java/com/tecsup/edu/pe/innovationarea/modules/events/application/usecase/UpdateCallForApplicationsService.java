package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateCallForApplicationsCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateCallForApplicationsUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallApplicationLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.CallForApplicationsRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.CallForApplicationsNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.CallUpdatePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
public class UpdateCallForApplicationsService implements UpdateCallForApplicationsUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final CallForApplicationsRepositoryPort callRepository;
    private final CallApplicationLookupPort applicationLookup;
    private final Clock clock;

    public UpdateCallForApplicationsService(EventEditionRepositoryPort editionRepository,
                                            CallForApplicationsRepositoryPort callRepository,
                                            CallApplicationLookupPort applicationLookup,
                                            Clock clock) {
        this.editionRepository = editionRepository;
        this.callRepository = callRepository;
        this.applicationLookup = applicationLookup;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CallForApplicationsResult update(UpdateCallForApplicationsCommand command) {
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        CallForApplications current = callRepository.findById(command.callId())
                .orElseThrow(() -> new CallForApplicationsNotFoundException(command.callId()));
        if (!current.editionId().equals(command.editionId())) {
            throw new BusinessException("EVENT_CALL_MISMATCH", "Call does not belong to the provided event edition");
        }
        CallForApplications updated = current.updateDetails(command.title(), command.description(), command.startDate(),
                command.endDate(), command.rules(), command.requirements(), command.maxTeamSize(),
                command.actorId(), clock.instant());
        boolean hasApplications = applicationLookup.existsApplicationsByCallId(current.id());
        CallUpdatePolicy.validateUpdate(current, updated, edition, hasApplications, LocalDate.now(clock));
        if (callRepository.existsOverlappingByEditionIdExcludingId(updated.editionId(), updated.id(),
                updated.startDate(), updated.endDate())) {
            throw new BusinessException("EVENT_CALL_DATE_OVERLAP",
                    "Call dates overlap with another call in the same event edition");
        }
        return EventApplicationMapper.toResult(callRepository.save(updated));
    }
}
