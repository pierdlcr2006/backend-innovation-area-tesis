package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;
import java.util.UUID;

public interface ProjectPdfDocumentContentPort {

    List<ProjectPdfDocument> findProjectPdfs(UUID projectId);

    List<ProjectChatMedia> findChatMediaByDocumentIds(List<UUID> documentIds);
}
