package com.tecsup.edu.pe.innovationarea.modules.events.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.events.application.dto.result.CallForApplicationsResult;

import java.util.List;
import java.util.UUID;

public interface ListCallsForApplicationsUseCase {

    List<CallForApplicationsResult> listByEdition(UUID editionId);
}
