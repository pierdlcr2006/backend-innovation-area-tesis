package com.tecsup.edu.pe.innovationarea.modules.auth.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.auth.application.port.out.ApplicantAccessRequestPort;
import com.tecsup.edu.pe.innovationarea.modules.auth.domain.model.ApplicantAccessRequest;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicantAccessService {
    private final ApplicantAccessRequestPort requests;

    private final ApplicationEventPublisher events;

    public ApplicantAccessService(ApplicantAccessRequestPort requests, ApplicationEventPublisher events) {
        this.events = events;
        this.requests = requests;
    }

    @Transactional(readOnly = true)
    public ApplicantAccessRequest getMine(UUID userId) {
        return requests.findByUser(userId).orElse(null);
    }

    @Transactional
    public ApplicantAccessRequest request(UUID userId) {
        var previous = requests.findByUser(userId);
        if (previous.isPresent() && previous.get().approvedAt() != null) return previous.get();
        var id = UUID.randomUUID();
        if (requests.create(id, userId)) {
            events.publishEvent(new ApplicantAccessEvent(id, userId, true, false));
        }
        return requests.findByUser(userId).orElseThrow();
    }

    @Transactional(readOnly = true)
    public PendingPage pending(int page, int size) {
        return new PendingPage(requests.findPending((long) page * size, size), requests.countPending());
    }

    @Transactional
    public ApplicantAccessRequest approve(UUID requestId, UUID actorId) {
        var request = requests.lockById(requestId)
                .orElseThrow(() -> new BusinessException("APPLICANT_REQUEST_NOT_FOUND", "La solicitud no existe."));
        if (request.approvedAt() != null) return request;
        if (request.rejectedAt() != null) throw alreadyDecided();
        if (!requests.grantApplicantRole(request.userId())) {
            throw new BusinessException("APPLICANT_ACCESS_UNAVAILABLE", "La cuenta o el rol Postulante no está activo.");
        }
        requests.approve(requestId, actorId);
        events.publishEvent(new ApplicantAccessEvent(requestId, request.userId(), false, true));
        return requests.findByUser(request.userId()).orElseThrow();
    }

    @Transactional
    public ApplicantAccessRequest reject(UUID requestId, UUID actorId, String reason) {
        var request = requests.lockById(requestId)
                .orElseThrow(() -> new BusinessException("APPLICANT_REQUEST_NOT_FOUND", "La solicitud no existe."));
        if (request.rejectedAt() != null) return request;
        if (request.approvedAt() != null) throw alreadyDecided();
        requests.reject(requestId, actorId, reason.strip());
        events.publishEvent(new ApplicantAccessEvent(requestId, request.userId(), false, false));
        return requests.lockById(requestId).orElseThrow();
    }

    private BusinessException alreadyDecided() {
        return new BusinessException("APPLICANT_REQUEST_ALREADY_DECIDED", "La solicitud ya tiene una decisión.");
    }

    public record PendingPage(List<ApplicantAccessRequest> items, long total) {}
}
