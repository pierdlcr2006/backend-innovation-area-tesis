package com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.adapter;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.mapper.InnovationLinePersistenceMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.infrastructure.persistence.repository.SpringDataInnovationLineRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Component
public class InnovationLinePersistenceAdapter implements InnovationLineRepositoryPort {

    private final SpringDataInnovationLineRepository innovationLineRepository;

    public InnovationLinePersistenceAdapter(SpringDataInnovationLineRepository innovationLineRepository) {
        this.innovationLineRepository = innovationLineRepository;
    }

    @Override
    public Optional<InnovationLine> findActiveByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return innovationLineRepository.findByCodeAndActiveTrue(code.trim().toUpperCase(Locale.ROOT))
                .map(InnovationLinePersistenceMapper::toDomain);
    }

    @Override
    public Optional<InnovationLine> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return innovationLineRepository.findByCode(code.trim().toUpperCase(Locale.ROOT))
                .map(InnovationLinePersistenceMapper::toDomain);
    }

    @Override
    public Optional<InnovationLine> findById(UUID id) {
        return innovationLineRepository.findById(id).map(InnovationLinePersistenceMapper::toDomain);
    }

    @Override
    public List<InnovationLine> findAllActive() {
        return innovationLineRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(InnovationLinePersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public InnovationLine save(InnovationLine innovationLine) {
        return InnovationLinePersistenceMapper.toDomain(
                innovationLineRepository.save(InnovationLinePersistenceMapper.toEntity(innovationLine))
        );
    }
}
