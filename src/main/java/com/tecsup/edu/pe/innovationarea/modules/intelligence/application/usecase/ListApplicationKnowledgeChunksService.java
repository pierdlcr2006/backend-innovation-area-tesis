package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ApplicationKnowledgeChunkResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ApplicationIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListApplicationKnowledgeChunksUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ApplicationKnowledgeVectorPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListApplicationKnowledgeChunksService implements ListApplicationKnowledgeChunksUseCase {

    private final ApplicationKnowledgeVectorPort vectorPort;

    public ListApplicationKnowledgeChunksService(ApplicationKnowledgeVectorPort vectorPort) {
        this.vectorPort = vectorPort;
    }

    @Override
    public List<ApplicationKnowledgeChunkResult> list(UUID applicationId) {
        return vectorPort.listByApplicationId(applicationId).stream()
                .map(ApplicationIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
