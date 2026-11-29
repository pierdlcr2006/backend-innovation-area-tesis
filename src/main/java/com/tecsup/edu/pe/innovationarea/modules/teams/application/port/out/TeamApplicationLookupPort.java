package com.tecsup.edu.pe.innovationarea.modules.teams.application.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamApplicationLookupPort {

    Optional<ApplicationSnapshot> findByIdForUpdate(UUID applicationId);

    record ApplicationSnapshot(UUID id, String title, String status, String campusCode,
                               UUID applicantUserId, List<UUID> memberUserIds) {
    }
}
