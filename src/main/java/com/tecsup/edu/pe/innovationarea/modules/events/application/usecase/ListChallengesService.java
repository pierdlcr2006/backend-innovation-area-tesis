package com.tecsup.edu.pe.innovationarea.modules.events.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.ChallengeResult;
import com.tecsup.edu.pe.innovationarea.modules.events.application.mapper.EventApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.in.ListChallengesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.EventEditionRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.exception.EventEditionNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListChallengesService implements ListChallengesUseCase {

    private final EventEditionRepositoryPort editionRepository;
    private final ChallengeRepositoryPort challengeRepository;

    public ListChallengesService(EventEditionRepositoryPort editionRepository, ChallengeRepositoryPort challengeRepository) {
        this.editionRepository = editionRepository;
        this.challengeRepository = challengeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChallengeResult> listByEdition(UUID editionId) {
        editionRepository.findById(editionId).orElseThrow(() -> new EventEditionNotFoundException(editionId));
        return challengeRepository.findAllByEditionId(editionId).stream()
                .map(EventApplicationMapper::toResult)
                .toList();
    }
}
