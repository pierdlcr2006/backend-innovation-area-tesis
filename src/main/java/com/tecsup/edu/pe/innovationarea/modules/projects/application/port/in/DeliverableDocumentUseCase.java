package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.DeliverableAiReview;

import java.util.UUID;

public interface DeliverableDocumentUseCase {
    record File(String name, String contentType, byte[] content) { }

    File download(UUID projectId, UUID deliverableId, UUID documentId);
    DeliverableAiReview review(UUID projectId, UUID deliverableId, UUID documentId);
}
