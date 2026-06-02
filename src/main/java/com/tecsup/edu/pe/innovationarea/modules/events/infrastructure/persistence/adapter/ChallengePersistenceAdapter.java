package com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.events.application.port.out.ChallengeRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.Challenge;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.mapper.EventPersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.events.infrastructure.persistence.repository.SpringDataChallengeRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ChallengePersistenceAdapter implements ChallengeRepositoryPort {

    private final SpringDataChallengeRepository challengeRepository;

    public ChallengePersistenceAdapter(SpringDataChallengeRepository challengeRepository) {
        this.challengeRepository = challengeRepository;
    }

    @Override
    public List<Challenge> findAllByEditionId(UUID editionId) {
        return challengeRepository.findAllByEditionIdOrderByCreatedAtDesc(editionId).stream()
                .map(EventPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Challenge save(Challenge challenge) {
        return EventPersistenceMapper.toDomain(challengeRepository.save(EventPersistenceMapper.toEntity(challenge)));
    }
}
