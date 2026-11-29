package com.tecsup.edu.pe.innovationarea.modules.users.application.port.out.imports;

import java.util.UUID;

public interface UserImportAsyncProcessorPort {

    void process(UUID batchId);
}
