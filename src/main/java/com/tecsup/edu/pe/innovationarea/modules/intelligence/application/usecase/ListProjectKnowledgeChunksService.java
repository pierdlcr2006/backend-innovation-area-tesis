package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.dto.result.ProjectKnowledgeChunkResult;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.mapper.ProjectIntelligenceApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.in.ListProjectKnowledgeChunksUseCase;
import com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out.ProjectKnowledgeVectorPort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ListProjectKnowledgeChunksService implements ListProjectKnowledgeChunksUseCase {

    private final ProjectKnowledgeVectorPort vectorPort;

    public ListProjectKnowledgeChunksService(ProjectKnowledgeVectorPort vectorPort) {
        this.vectorPort = vectorPort;
    }

    @Override
    public List<ProjectKnowledgeChunkResult> list(UUID projectId) {
        return vectorPort.listByProjectId(projectId).stream()
                .map(ProjectIntelligenceApplicationMapper::toResult)
                .toList();
    }
}
