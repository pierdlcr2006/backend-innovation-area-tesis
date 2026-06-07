package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import java.util.List;
import java.util.UUID;

public interface ApplicationPdfDocumentContentPort {

    List<ApplicationPdfPageDocument> findApplicationPdfPages(UUID applicationId);

    List<ApplicationChatMedia> findChatPageMediaByReferences(List<ApplicationPdfPageReference> references);
}
