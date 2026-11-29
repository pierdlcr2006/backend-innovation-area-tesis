package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.LocalDate;

public interface CallForApplicationsRepositoryPort {

    Optional<CallForApplications> findById(UUID id);

    List<CallForApplications> findAllByEditionId(UUID editionId);

    boolean existsOpenByEditionId(UUID editionId);

    boolean existsOverlappingByEditionIdExcludingId(UUID editionId, UUID excludedCallId, LocalDate startDate, LocalDate endDate);

    CallForApplications save(CallForApplications call);
}
