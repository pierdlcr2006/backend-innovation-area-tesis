package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexApplicationKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeReindexResult;

public interface ReindexApplicationKnowledgeUseCase {

    ApplicationKnowledgeReindexResult reindex(ReindexApplicationKnowledgeCommand command);
}
