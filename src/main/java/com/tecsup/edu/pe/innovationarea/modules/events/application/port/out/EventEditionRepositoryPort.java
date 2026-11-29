package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventEdition;
import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.EventPeriod;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventEditionRepositoryPort {

    Optional<EventEdition> findById(UUID id);

    boolean existsByEventIdAndYearAndPeriod(UUID eventId, int year, EventPeriod period);

    boolean existsByEventIdAndYearAndPeriodAndIdNot(UUID eventId, int year, EventPeriod period, UUID editionId);

    List<EventEdition> findAllByEventId(UUID eventId);

    EventEdition save(EventEdition edition);
}
