package com.tecsup.edu.pe.innovationarea.modules.applications.application.port.in;

import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.command.UploadApplicationDocumentCommand;
import com.tecsup.edu.pe.innovationarea.modules.applications.application.dto.result.ProjectApplicationResult;

public interface UploadApplicationDocumentUseCase {

    ProjectApplicationResult upload(UploadApplicationDocumentCommand command);
}
