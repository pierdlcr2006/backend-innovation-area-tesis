package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.ListInnovationLinesUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ListInnovationLinesService implements ListInnovationLinesUseCase {

    private final InnovationLineRepositoryPort innovationLineRepository;

    public ListInnovationLinesService(InnovationLineRepositoryPort innovationLineRepository) {
        this.innovationLineRepository = innovationLineRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InnovationLineResult> listActive() {
        return innovationLineRepository.findAllActive().stream()
                .map(ProjectApplicationMapper::toResult)
                .toList();
    }
}
