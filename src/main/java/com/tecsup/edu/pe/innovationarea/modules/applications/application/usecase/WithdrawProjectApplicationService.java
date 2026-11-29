package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.SubmitProjectApplicationCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.WithdrawProjectApplicationUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationLifecyclePolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class WithdrawProjectApplicationService implements WithdrawProjectApplicationUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationLifecyclePolicy lifecyclePolicy = new ApplicationLifecyclePolicy();
    private final Clock clock;

    public WithdrawProjectApplicationService(ProjectApplicationRepositoryPort applicationRepository, Clock clock) {
        this.applicationRepository = applicationRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult withdraw(SubmitProjectApplicationCommand command) {
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        application.withdraw(command.actorId(), clock.instant(), lifecyclePolicy);
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
