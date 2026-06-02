package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEvent;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.InnovationEventType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InnovationEventRepositoryPort {

    Optional<InnovationEvent> findById(UUID id);

    Optional<InnovationEvent> findByType(InnovationEventType type);

    List<InnovationEvent> findAll();

    InnovationEvent save(InnovationEvent event);
}
