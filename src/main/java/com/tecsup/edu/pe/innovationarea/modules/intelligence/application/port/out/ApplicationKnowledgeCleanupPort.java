package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.UUID;

public interface ApplicationKnowledgeCleanupPort {

    void deactivateDocumentChunks(UUID applicationId, UUID documentId);
}
