package com.tecsup.edu.pe.innovationarea.modules.users.application.usecase.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportTemplateResult;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports.DownloadUserImportTemplateUseCase;
import com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports.UserImportTemplatePort;
import org.springframework.stereotype.Service;

@Service
public class DownloadUserImportTemplateService implements DownloadUserImportTemplateUseCase {

    private final UserImportTemplatePort templatePort;

    public DownloadUserImportTemplateService(UserImportTemplatePort templatePort) {
        this.templatePort = templatePort;
    }

    @Override
    public UserImportTemplateResult downloadTemplate() {
        return templatePort.generateTemplate();
    }
}
