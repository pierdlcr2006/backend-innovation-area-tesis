package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;

import java.util.List;
import java.util.Optional;

public interface InnovationLineRepositoryPort {

    Optional<InnovationLine> findActiveByCode(String code);

    Optional<InnovationLine> findByCode(String code);

    List<InnovationLine> findAllActive();

    InnovationLine save(InnovationLine innovationLine);
}
