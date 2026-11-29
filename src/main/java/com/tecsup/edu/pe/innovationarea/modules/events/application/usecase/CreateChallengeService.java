package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.InnovationEventNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.service.ChallengeLifecyclePolicy;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateChallengeService implements CreateChallengeUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final InnovationEventRepositoryPort eventRepository;
    private final ChallengeRepositoryPort challengeRepository;
    private final Clock clock;

    public CreateChallengeService(EventEditionRepositoryPort editionRepository, InnovationEventRepositoryPort eventRepository,
                                  ChallengeRepositoryPort challengeRepository, Clock clock) {
        this.editionRepository = editionRepository;
        this.eventRepository = eventRepository;
        this.challengeRepository = challengeRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChallengeResult create(CreateChallengeCommand command) {
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        validateChallengeEdition(edition);
        ChallengeStatus status = EventUseCaseSupport.parseInitialStatus(command.status(), ChallengeStatus.class, ChallengeStatus.DRAFT);
        Challenge challenge = Challenge.create(command.editionId(), command.title(), command.description(), command.problemStatement(),
                command.expectedOutcome(), command.sponsor(), command.innovationLineCode(), status, command.actorId(), clock.instant());
        ChallengeLifecyclePolicy.validateCreation(challenge, edition);
        return EventApplicationMapper.toResult(challengeRepository.save(challenge));
    }

    private void validateChallengeEdition(EventEdition edition) {
        var event = eventRepository.findById(edition.eventId())
                .orElseThrow(() -> new InnovationEventNotFoundException(edition.eventId()));
        if (event.type() != InnovationEventType.INNOVATION_CHALLENGE) {
            throw new BusinessException("EVENT_CHALLENGE_NOT_ALLOWED",
                    "Challenges can only be created for Innovation Challenge editions");
        }
    }
}
