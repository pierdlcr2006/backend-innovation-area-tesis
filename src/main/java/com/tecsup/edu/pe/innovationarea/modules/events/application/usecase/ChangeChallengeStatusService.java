package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.ChangeChallengeStatusCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ChangeChallengeStatusUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.InnovationEventRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.ChallengeNotFoundException;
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
public class ChangeChallengeStatusService implements ChangeChallengeStatusUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final InnovationEventRepositoryPort eventRepository;
    private final ChallengeRepositoryPort challengeRepository;
    private final Clock clock;

    public ChangeChallengeStatusService(EventEditionRepositoryPort editionRepository,
                                        InnovationEventRepositoryPort eventRepository,
                                        ChallengeRepositoryPort challengeRepository,
                                        Clock clock) {
        this.editionRepository = editionRepository;
        this.eventRepository = eventRepository;
        this.challengeRepository = challengeRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChallengeResult change(ChangeChallengeStatusCommand command) {
        EventEdition edition = editionRepository.findById(command.editionId())
                .orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        validateChallengeEdition(edition);
        Challenge challenge = challengeRepository.findById(command.challengeId())
                .orElseThrow(() -> new ChallengeNotFoundException(command.challengeId()));
        if (!challenge.editionId().equals(command.editionId())) {
            throw new BusinessException("EVENT_CHALLENGE_MISMATCH", "Challenge does not belong to the provided event edition");
        }
        ChallengeStatus nextStatus = EventUseCaseSupport.parseEnum(command.status(), ChallengeStatus.class);
        ChallengeLifecyclePolicy.validateTransition(challenge, edition, nextStatus);
        return EventApplicationMapper.toResult(challengeRepository.save(challenge.changeStatus(nextStatus, command.actorId(), clock.instant())));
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
