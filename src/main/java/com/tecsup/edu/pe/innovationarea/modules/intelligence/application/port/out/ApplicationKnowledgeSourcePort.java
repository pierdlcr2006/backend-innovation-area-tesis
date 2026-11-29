package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeSource;

import java.util.List;
import java.util.UUID;

public interface ApplicationKnowledgeSourcePort {

    List<ApplicationKnowledgeSource> collectApplicationKnowledge(UUID applicationId);
}
