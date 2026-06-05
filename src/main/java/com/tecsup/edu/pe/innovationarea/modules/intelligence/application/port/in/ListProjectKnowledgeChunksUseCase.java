package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeChunkResult;

import java.util.List;
import java.util.UUID;

public interface ListProjectKnowledgeChunksUseCase {

    List<ProjectKnowledgeChunkResult> list(UUID projectId);
}
