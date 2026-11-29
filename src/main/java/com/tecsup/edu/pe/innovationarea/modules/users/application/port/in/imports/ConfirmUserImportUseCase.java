package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ConfirmUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;

public interface ConfirmUserImportUseCase {

    UserImportBatchResult confirm(ConfirmUserImportCommand command);
}
