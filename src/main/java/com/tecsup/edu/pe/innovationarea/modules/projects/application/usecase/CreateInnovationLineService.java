package com.tecsup.edu.pe.innovationarea.modules.projects.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.command.CreateInnovationLineCommand;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.dto.result.InnovationLineResult;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.mapper.ProjectApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.in.CreateInnovationLineUseCase;
import com.tecsup.edu.pe.innovationarea.modules.projects.application.port.out.InnovationLineRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.exception.InnovationLineAlreadyExistsException;
import com.tecsup.edu.pe.innovationarea.modules.projects.domain.model.InnovationLine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Locale;

@Service
public class CreateInnovationLineService implements CreateInnovationLineUseCase {

    private final InnovationLineRepositoryPort innovationLineRepository;
    private final Clock clock;

    public CreateInnovationLineService(InnovationLineRepositoryPort innovationLineRepository, Clock clock) {
        this.innovationLineRepository = innovationLineRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public InnovationLineResult create(CreateInnovationLineCommand command) {
        String code = command.code().trim().toUpperCase(Locale.ROOT);
        if (innovationLineRepository.findByCode(code).isPresent()) {
            throw new InnovationLineAlreadyExistsException(code);
        }
        InnovationLine innovationLine = InnovationLine.create(code, command.name(), command.description(), clock.instant());
        return ProjectApplicationMapper.toResult(innovationLineRepository.save(innovationLine));
    }
}
