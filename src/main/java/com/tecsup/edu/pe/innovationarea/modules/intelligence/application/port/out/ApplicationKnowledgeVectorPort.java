package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ApplicationKnowledgeChunk;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.RetrievedKnowledgeChunk;

import java.util.List;
import java.util.UUID;

public interface ApplicationKnowledgeVectorPort {

    void replaceApplicationChunks(UUID applicationId, List<ApplicationKnowledgeChunk> chunks);

    boolean hasActiveChunksByApplicationId(UUID applicationId);

    List<RetrievedKnowledgeChunk> search(ApplicationKnowledgeSearchRequest request);

    List<ApplicationKnowledgeChunk> listByApplicationId(UUID applicationId);
}
