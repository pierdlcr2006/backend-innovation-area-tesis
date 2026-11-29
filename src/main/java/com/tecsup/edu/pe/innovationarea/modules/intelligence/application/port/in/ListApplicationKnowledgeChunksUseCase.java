package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeChunkResult;

import java.util.List;
import java.util.UUID;

public interface ListApplicationKnowledgeChunksUseCase {

    List<ApplicationKnowledgeChunkResult> list(UUID applicationId);
}
