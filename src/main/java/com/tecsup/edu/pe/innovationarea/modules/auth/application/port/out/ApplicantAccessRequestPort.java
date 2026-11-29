package com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.ApplicantAccessRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicantAccessRequestPort {
    Optional<ApplicantAccessRequest> findByUser(UUID userId);
    Optional<ApplicantAccessRequest> lockById(UUID requestId);
    boolean create(UUID requestId, UUID userId);
    List<ApplicantAccessRequest> findPending(long offset, int limit);
    long countPending();
    boolean grantApplicantRole(UUID userId);
    void reject(UUID requestId, UUID actorId, String reason);
    void approve(UUID requestId, UUID actorId);
}
