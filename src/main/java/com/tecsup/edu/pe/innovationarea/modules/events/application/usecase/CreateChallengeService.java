package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.command.CreateChallengeCommand;
import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.CreateChallengeUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.ChallengeStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class CreateChallengeService implements CreateChallengeUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final ChallengeRepositoryPort challengeRepository;
    private final Clock clock;

    public CreateChallengeService(EventEditionRepositoryPort editionRepository, ChallengeRepositoryPort challengeRepository, Clock clock) {
        this.editionRepository = editionRepository;
        this.challengeRepository = challengeRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ChallengeResult create(CreateChallengeCommand command) {
        editionRepository.findById(command.editionId()).orElseThrow(() -> new EventEditionNotFoundException(command.editionId()));
        ChallengeStatus status = EventUseCaseSupport.parseEnumOrDefault(command.status(), ChallengeStatus.class, ChallengeStatus.DRAFT);
        Challenge challenge = Challenge.create(command.editionId(), command.title(), command.description(), command.problemStatement(),
                command.expectedOutcome(), command.sponsor(), command.innovationLineCode(), status, command.actorId(), clock.instant());
        return EventApplicationMapper.toResult(challengeRepository.save(challenge));
    }
}
