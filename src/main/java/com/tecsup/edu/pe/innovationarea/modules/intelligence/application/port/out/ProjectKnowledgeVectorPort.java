package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.util.List;
import java.util.UUID;

public interface ProjectKnowledgeVectorPort {

    void replaceProjectChunks(UUID projectId, List<ProjectKnowledgeChunk> chunks);

    List<RetrievedKnowledgeChunk> search(ProjectKnowledgeSearchRequest request);

    List<ProjectKnowledgeChunk> listByProjectId(UUID projectId);
}
