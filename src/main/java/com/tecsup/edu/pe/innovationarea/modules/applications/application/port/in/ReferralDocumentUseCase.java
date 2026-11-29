package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import java.util.List;
import java.util.UUID;

public interface ReferralDocumentUseCase {
    record File(String name, String contentType, byte[] content) {}
    enum Verdict { MAL, NECESITA_MEJORA, LISTO }
    enum Severity { ERROR, MEJORA, VERIFICAR }
    record Finding(Severity severity, String quote, String issue, String correction) {}
    record Review(Verdict verdict, String summary, List<Finding> findings, boolean partial) {}

    File download(UUID teacherId, UUID referralId, UUID documentId);
    Review review(UUID teacherId, UUID referralId, UUID documentId);
}
