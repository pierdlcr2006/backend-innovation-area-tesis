package com.tecsup.edu.pe.innovationarea.modules.applications.application.usecase;

import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationDocumentType;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.model.ApplicationStatus;
import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UploadApplicationDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.mapper.ApplicationApplicationMapper;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in.UploadApplicationDocumentUseCase;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStoragePort;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ApplicationDocumentStorageRequest;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.port.out.ProjectApplicationRepositoryPort;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.exception.ProjectApplicationNotFoundException;
import com.tecsup.edu.pe.innovationarea.modules.applications.domain.service.ApplicationDocumentPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class UploadApplicationDocumentService implements UploadApplicationDocumentUseCase {

    private final ProjectApplicationRepositoryPort applicationRepository;
    private final ApplicationDocumentStoragePort documentStorage;
    private final Clock clock;

    public UploadApplicationDocumentService(ProjectApplicationRepositoryPort applicationRepository,
                                            ApplicationDocumentStoragePort documentStorage,
                                            Clock clock) {
        this.applicationRepository = applicationRepository;
        this.documentStorage = documentStorage;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProjectApplicationResult upload(UploadApplicationDocumentCommand command) {
        var documentType = ApplicationUseCaseSupport.parseDocumentType(command.documentType());
        var application = applicationRepository.findById(command.applicationId())
                .orElseThrow(() -> new ProjectApplicationNotFoundException(command.applicationId()));
        application.ensureEditableBy(command.actorId());
        if (documentType == ApplicationDocumentType.PROPOSAL && application.status() != ApplicationStatus.OBSERVED) {
            throw new BusinessException("APPLICATION_PROPOSAL_REPLACEMENT_NOT_ALLOWED",
                    "Solo puedes adjuntar una versión corregida cuando la postulación está observada");
        }
        ApplicationDocumentPolicy.validate(documentType, command.fileName(), command.contentType(), command.size(),
                command.content());
        var stored = documentStorage.store(new ApplicationDocumentStorageRequest(command.applicationId(),
                command.fileName(), command.contentType(), command.size(), command.content()));
        application.addDocument(stored.fileName(), stored.fileUrl(), stored.contentType(), stored.size(),
                documentType, command.actorId(), clock.instant());
        return ApplicationApplicationMapper.toResult(applicationRepository.save(application));
    }
}
