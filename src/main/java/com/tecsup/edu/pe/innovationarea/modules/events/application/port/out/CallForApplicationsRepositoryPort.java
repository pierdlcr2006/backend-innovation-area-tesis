package com.tecsup.edu.pe.innovationarea.modules.events.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.events.domain.model.CallForApplications;

import java.util.List;
import java.util.UUID;

public interface CallForApplicationsRepositoryPort {

    List<CallForApplications> findAllByEditionId(UUID editionId);

    CallForApplications save(CallForApplications call);
}
