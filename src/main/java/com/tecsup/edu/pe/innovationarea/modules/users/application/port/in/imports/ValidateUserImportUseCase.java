package com.tecsup.edu.pe.innovationarea.modules.users.application.port.in.imports;

import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.command.imports.ValidateUserImportCommand;
import com.tecsup.edu.pe.innovationarea.modules.users.application.dto.result.imports.UserImportBatchResult;

public interface ValidateUserImportUseCase {

    UserImportBatchResult validate(ValidateUserImportCommand command);
}
