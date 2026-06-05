package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.command.ReindexProjectKnowledgeCommand;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeReindexResult;

public interface ReindexProjectKnowledgeUseCase {

    ProjectKnowledgeReindexResult reindex(ReindexProjectKnowledgeCommand command);
}
