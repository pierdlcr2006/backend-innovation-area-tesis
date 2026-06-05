package com.tecsup.edu.pe.innovationarea.modules.intelligence.application.port.out;

import com.tecsup.edu.pe.innovationarea.modules.intelligence.domain.model.ProjectKnowledgeSource;

import java.util.List;
import java.util.UUID;

public interface ProjectKnowledgeSourcePort {

    List<ProjectKnowledgeSource> collectProjectKnowledge(UUID projectId);
}
