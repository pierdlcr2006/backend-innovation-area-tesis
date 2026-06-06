package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;
import java.util.UUID;

public interface ProjectPdfDocumentContentPort {

    List<ProjectPdfPageDocument> findProjectPdfPages(UUID projectId);

    List<ProjectChatMedia> findChatPageMediaByReferences(List<ProjectPdfPageReference> references);
}
