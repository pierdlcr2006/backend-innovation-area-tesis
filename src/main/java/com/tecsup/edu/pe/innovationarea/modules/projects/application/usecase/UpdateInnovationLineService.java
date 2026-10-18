package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.UpdateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.UpdateInnovationLineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InnovationLineNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UpdateInnovationLineService implements UpdateInnovationLineUseCase {

    private final InnovationLineRepositoryPort repository;
    private final Clock clock;

    public UpdateInnovationLineService(InnovationLineRepositoryPort repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public InnovationLineResult update(UpdateInnovationLineCommand command) {
        var line = repository.findById(command.id()).orElseThrow(() ->
                new InnovationLineNotFoundException(command.id().toString()));
        return ProjectApplicationMapper.toResult(repository.save(
                line.update(command.name(), command.description(), command.active(), clock.instant())));
    }
}
