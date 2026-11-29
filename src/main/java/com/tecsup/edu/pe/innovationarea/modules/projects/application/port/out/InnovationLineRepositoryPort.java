package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InnovationLineRepositoryPort {

    Optional<InnovationLine> findActiveByCode(String code);

    Optional<InnovationLine> findByCode(String code);

    Optional<InnovationLine> findById(UUID id);

    List<InnovationLine> findAllActive();

    InnovationLine save(InnovationLine innovationLine);
}
