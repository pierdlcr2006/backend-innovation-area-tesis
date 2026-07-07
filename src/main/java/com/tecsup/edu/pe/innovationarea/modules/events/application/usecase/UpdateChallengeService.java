package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.UpdateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.UpdateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeApplicationLookupPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.ChallengeNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.ChallengeUpdatePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateChallengeService implements UpdateChallengeUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final InnovationEventRepositoryPort eventRepository;
    private final ChallengeRepositoryPort challengeRepository;
    private final ChallengeApplicationLookupPort applicationLookup;
    private final Clock clock;

    public UpdateChallengeService(EventEditionRepositoryPort editionRepository,
                                  InnovationEventRepositoryPort eventRepository,
                                  ChallengeRepositoryPort challengeRepository,
                                  ChallengeApplicationLookupPort applicationLookup,
                                  Clock clock) {
        this.editionRepository = editionRepository;
        this.eventRepository = eventRepository;
        this.challengeRepository = challengeRepository;
        this.applicationLookup = applicationLookup;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChallengeResult update(UpdateChallengeCommand command) {
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        validateChallengeEdition(edition);
        Challenge current = challengeRepository.findById(command.challengeId())
                .orElseThrow(() -> new ChallengeNotFoundException(command.challengeId()));
        if (!current.editionId().equals(command.editionId())) {
            throw new BusinessException("EVENT_CHALLENGE_MISMATCH", "Challenge does not belong to the provided event edition");
        }
        Challenge updated = current.updateDetails(command.title(), command.description(), command.problemStatement(),
                command.expectedOutcome(), command.sponsor(), command.innovationLineCode(), command.actorId(), clock.instant());
        boolean hasApplications = applicationLookup.existsApplicationsByChallengeId(current.id());
        ChallengeUpdatePolicy.validateUpdate(current, updated, edition, hasApplications);
        return EventApplicationMapper.toResult(challengeRepository.save(updated));
    }

    private void validateChallengeEdition(EventEdition edition) {
        var event = eventRepository.findById(edition.eventId())
                .orElseThrow(() -> new InnovationEventNotFoundException(edition.eventId()));
        if (event.type() != InnovationEventType.INNOVATION_CHALLENGE) {
            throw new BusinessException("EVENT_CHALLENGE_NOT_ALLOWED",
                    "Challenges can only be managed for Innovation Challenge editions");
        }
    }
}
