package com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out;

import java.util.UUID;

public interface ProjectKnowledgeCleanupPort {

    void deactivateDocumentChunks(UUID projectId, UUID documentId);
}
